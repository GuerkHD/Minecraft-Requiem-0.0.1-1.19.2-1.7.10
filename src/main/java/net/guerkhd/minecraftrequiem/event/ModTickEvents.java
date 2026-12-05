package net.guerkhd.minecraftrequiem.event;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.effect.BombEffect;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.SheerHeartAttack;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandAbilities;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * The player tick and the item pickup.
 */
@Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID)
public class ModTickEvents
{
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        // Once per tick is enough, not in both phases.
        if(event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER || !(event.player instanceof ServerPlayer player)) return;

        PlayerStand stand = PlayerStand.get(player);
        if(stand == null) return;

        StandManager.ensureStandEntity(player, stand);
        StandManager.keepStandEffects(player, stand);
        clearLostBomb(player, stand);
        refreshThreeFreeze(player, stand);
        greenDay(player, stand);
        glowClosest(player, stand);
        refreshHellDamage(player, stand);
    }

    @SubscribeEvent
    public static void onItemPickup(PlayerEvent.ItemPickupEvent event)
    {
        Player player = event.getEntity();
        Level level = player.getLevel();

        if(!level.isClientSide() && player.getName().getString().equals("Knorke75") && event.getStack().is(Items.DIAMOND))
        {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CREEPER_PRIMED, SoundSource.VOICE, 8f, level.random.nextFloat() * 0.1f + 0.9f);
        }
    }

    private static void greenDay(ServerPlayer player, PlayerStand stand)
    {
        MobEffectInstance effect = player.getEffect(ModEffects.GREEN_DAY.get());
        if(effect == null) return;

        double down = stand.getMaxY() - player.getY();
        int amplifier = down > 0 ? (int) Math.min(5, Math.round(down)) : 0;

        // Replacing the effect every tick sent a lot of packets; only replace it when the strength changes.
        if(effect.getAmplifier() != amplifier)
        {
            int duration = effect.getDuration();
            player.removeEffect(ModEffects.GREEN_DAY.get());
            // Not ambient: the green particles stay as visible as when Green Day first hit.
            player.addEffect(new MobEffectInstance(ModEffects.GREEN_DAY.get(), duration, amplifier, false, true, true));
        }
    }

    /**
     * Killer Queen: once no bomb is left in range (the target died, despawned or got too far away), a new one can be placed.
     * The bomb used to stay marked as placed until it was detonated into nothing, which cost food.
     * Same 50 block range in which ModEvents keeps bombs alive and StandAbilities detonates them.
     */
    private static void clearLostBomb(ServerPlayer player, PlayerStand stand)
    {
        if(!stand.getBomb() || player.tickCount % 10 != 0) return;

        boolean anyLeft = !player.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(50),
                entity -> BombEffect.isBombOf(entity, player)).isEmpty();
        if(anyLeft) return;

        stand.setBomb(false);
        stand.sync(player);
    }

    private static void refreshThreeFreeze(ServerPlayer player, PlayerStand stand)
    {
        if(stand.getStandType() != StandType.ECHOES || !stand.getStandActive()) return;

        List<LivingEntity> list = player.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5),
                entity -> entity != player && entity.hasEffect(ModEffects.THREE_FREEZE.get()));
        for(LivingEntity ent : list)
        {
            ent.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 20, 0, false, false, true));
        }
    }

    /**
     * The HUD shows what Highway to Hell's ability costs. Only the server can work it out, so it sends it when it changes.
     */
    private static void refreshHellDamage(ServerPlayer player, PlayerStand stand)
    {
        if(stand.getStandType() != StandType.HIGHWAY_TO_HELL || !stand.getStandActive()) return;

        float damage = StandAbilities.highwayToHellDamage(player);
        if(damage != stand.getHellDamage())
        {
            stand.setHellDamage(damage);
            stand.sync(player);
        }
    }

    /**
     * Highway to Hell: the entity that its damage would go to glows.
     */
    private static void glowClosest(ServerPlayer player, PlayerStand stand)
    {
        if(stand.getStandType() != StandType.HIGHWAY_TO_HELL || !stand.getStandActive()) return;

        LivingEntity closest = getClosest(player, 20);
        if(closest != null) closest.addEffect(new MobEffectInstance(MobEffects.GLOWING, 10, 0, false, false));
    }

    /**
     * The closest living entity around the user, ignoring the user, stands and Sheer Heart Attack: none of them can be
     * hurt, so Highway to Hell's damage would be lost on them.
     */
    static LivingEntity getClosest(LivingEntity user, double range)
    {
        List<LivingEntity> list = user.level.getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(range),
                entity -> entity != user && !ModEvents.isStand(entity) && !(entity instanceof SheerHeartAttack));

        LivingEntity closest = null;
        for(LivingEntity livingEntity : list)
        {
            if(closest == null || livingEntity.distanceToSqr(user) < closest.distanceToSqr(user)) closest = livingEntity;
        }
        return closest;
    }
}
