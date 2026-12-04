package net.guerkhd.minecraftrequiem.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.effect.BombEffect;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.effect.ModPotion;
import net.guerkhd.minecraftrequiem.entity.EntityStand;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.StandSettingsS2CPacket;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.List;

/**
 * Forge event bus handlers. Tick based handlers are in {@link ModTickEvents}, client only ones in {@link ClientEvents}.
 */
public class ModEvents
{
    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event)
    {
        if(event.entity instanceof EntityPlayer && PlayerStand.get((EntityPlayer) event.entity) == null)
        {
            PlayerStand.register((EntityPlayer) event.entity);
        }
    }

    @SubscribeEvent
    public void onPlayerCloned(PlayerEvent.Clone event)
    {
        // Keeps the stand on death and when coming back from the End.
        PlayerStand oldStore = PlayerStand.get(event.original);
        PlayerStand newStore = PlayerStand.get(event.entityPlayer);

        if(oldStore != null && newStore != null) newStore.copyFrom(oldStore);
    }

    @SubscribeEvent
    public void onPlayerJoinWorld(EntityJoinWorldEvent event)
    {
        if(!event.world.isRemote && event.entity instanceof EntityPlayerMP)
        {
            EntityPlayerMP player = (EntityPlayerMP) event.entity;
            PlayerStand stand = PlayerStand.get(player);
            if(stand != null) stand.sync();
            ModMessages.sendToPlayer(StandSettingsS2CPacket.fromConfig(), player);
        }
    }

    /**
     * Frozen in stopped time: no hits, arrows or fireballs. Holding the position alone let a zombie right next to you keep hitting.
     */
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event)
    {
        Entity source = event.source.getEntity();
        if(source instanceof EntityLivingBase && ((EntityLivingBase) source).isPotionActive(ModEffects.TIME_STOP)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event)
    {
        EntityLivingBase entity = event.entityLiving;
        Entity source = event.source.getEntity();
        float amount = event.ammount;

        if(!entity.worldObj.isRemote)
        {
            threeFreeze(entity, source);
            reflectDmg(entity, amount);
            applyBomb(entity, source);
            timeSkip(entity, source, event);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event)
    {
        EntityLivingBase entity = event.entityLiving;

        // Effect ticks (see ModPotion for why they aren't in Potion.performEffect).
        for(ModPotion potion : ModEffects.all())
        {
            PotionEffect effect = entity.getActivePotionEffect(potion);
            if(effect != null) potion.livingTick(entity, effect.getAmplifier());
        }

        if(!entity.worldObj.isRemote) refreshBomb(entity);
    }

    private static void refreshBomb(EntityLivingBase entity)
    {
        if(entity.isPotionActive(ModEffects.BOMB))
        {
            List<EntityPlayer> list = entity.worldObj.getEntitiesWithinAABB(EntityPlayer.class, entity.boundingBox.expand(50, 50, 50));

            for(EntityPlayer player : list)
            {
                if(getBomb(player) && BombEffect.isBombOf(entity, player)) entity.addPotionEffect(new PotionEffect(ModEffects.BOMB.id, 20, 0));
            }
        }
    }

    private static void threeFreeze(EntityLivingBase entity, Entity source)
    {
        if(!(source instanceof EntityPlayerMP) || isStand(entity)) return;
        EntityPlayerMP player = (EntityPlayerMP) source;
        if(getStandType(player) != StandType.ECHOES || !standIsActive(player)) return;

        int food = player.getFoodStats().getFoodLevel();

        if(food >= MinecraftRequiemCommonConfig.ECHOES_ACT_3_COST)
        {
            entity.addPotionEffect(new PotionEffect(ModEffects.THREE_FREEZE.id, 20, 0));
            if(StandManager.isSurvival(player)) StandManager.setFoodLevel(player, food - MinecraftRequiemCommonConfig.ECHOES_ACT_3_COST);
            StandManager.playSound(entity.worldObj, player, ModSounds.THREE_FREEZE, 1f);
        }
        else
        {
            StandManager.abilityFailed(entity.worldObj, player);
        }
    }

    private static void reflectDmg(EntityLivingBase entity, float amount)
    {
        if(entity instanceof EntityPlayer && getStandType((EntityPlayer) entity) == StandType.HIGHWAY_TO_HELL && standIsActive((EntityPlayer) entity))
        {
            EntityLivingBase closest = ModTickEvents.getClosest(entity, 20);
            if(closest != null) closest.attackEntityFrom(DamageSource.magic, amount);
        }
    }

    private static void applyBomb(EntityLivingBase entity, Entity source)
    {
        if(source instanceof EntityPlayerMP && !isStand(entity))
        {
            EntityPlayerMP player = (EntityPlayerMP) source;
            PlayerStand stand = PlayerStand.get(player);

            if(stand != null && stand.getStandType() == StandType.KILLER_QUEEN && stand.getStandActive() && !stand.getBomb())
            {
                BombEffect.place(entity, player);

                stand.setBomb(true);
                stand.sync();
            }
        }
    }

    private static void timeSkip(EntityLivingBase target, Entity source, LivingHurtEvent event)
    {
        if(source instanceof EntityLivingBase && target instanceof EntityPlayerMP && target.isPotionActive(ModEffects.EPITAPH))
        {
            EntityLivingBase entity = (EntityLivingBase) source;
            EntityPlayerMP player = (EntityPlayerMP) target;

            Vec3 behind = behindTP(entity, 0);
            player.playerNetServerHandler.setPlayerLocation(behind.xCoord, behind.yCoord, behind.zCoord, entity.rotationYaw, entity.rotationPitch);
            player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 40, 1));
            event.setCanceled(true);
            player.removePotionEffect(ModEffects.EPITAPH.id);

            StandManager.playSound(target.worldObj, player, ModSounds.KING_CRIMSON, 1f);
        }
    }

    /**
     * The spot 1.5 blocks behind an entity. Only the direction it faces counts, not where it looks up or down:
     * with the look vector (1.19), an attacker looking down at its target had that spot right inside itself.
     */
    private static Vec3 behindTP(EntityLivingBase target, double yOffset)
    {
        float yaw = target.rotationYaw * (float) Math.PI / 180F;
        return Vec3.createVectorHelper(target.posX + MathHelper.sin(yaw) * 1.5, target.boundingBox.minY + yOffset, target.posZ - MathHelper.cos(yaw) * 1.5);
    }

    static StandType getStandType(EntityPlayer player)
    {
        PlayerStand stand = PlayerStand.get(player);
        return stand != null ? stand.getStandType() : StandType.UNKNOWN;
    }

    static boolean standIsActive(EntityPlayer player)
    {
        PlayerStand stand = PlayerStand.get(player);
        return stand != null && stand.getStandActive();
    }

    static boolean getBomb(EntityPlayer player)
    {
        PlayerStand stand = PlayerStand.get(player);
        return stand != null && stand.getStandUser() && stand.getStandType() == StandType.KILLER_QUEEN && stand.getBomb();
    }

    static boolean isStand(Entity entity)
    {
        return entity instanceof EntityStand;
    }
}
