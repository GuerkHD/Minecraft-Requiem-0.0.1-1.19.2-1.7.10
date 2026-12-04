package net.guerkhd.minecraftrequiem.event;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.command.StandCommand;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.effect.BombEffect;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.StandSettingsS2CPacket;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandMath;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Forge event bus handlers. Tick based handlers are in {@link ModTickEvents}, client only ones in {@link ClientEvents}.
 */
@Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID)
public class ModEvents
{
    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event)
    {
        event.register(PlayerStand.class);
    }

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event)
    {
        if(event.getObject() instanceof Player && !event.getObject().getCapability(PlayerStandProvider.PLAYER_STAND).isPresent())
        {
            event.addCapability(new ResourceLocation(MinecraftRequiem.MOD_ID, "properties"), new PlayerStandProvider());
        }
    }

    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event)
    {
        // Keeps the stand on death. Coming back from the End keeps the capability anyway.
        if(!event.isWasDeath()) return;

        Player original = event.getOriginal();
        original.reviveCaps(); // the dead player's capabilities are already invalidated
        PlayerStand oldStore = PlayerStand.get(original);
        PlayerStand newStore = PlayerStand.get(event.getEntity());
        if(oldStore != null && newStore != null) newStore.copyFrom(oldStore);
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event)
    {
        if(!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer player)
        {
            PlayerStand stand = PlayerStand.get(player);
            if(stand != null) stand.sync(player);
            ModMessages.sendToPlayer(StandSettingsS2CPacket.fromConfig(), player);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event)
    {
        StandCommand.register(event.getDispatcher());
    }

    /**
     * Frozen in stopped time: no hits, arrows or fireballs. Holding the position alone let a zombie right next to you keep hitting.
     */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event)
    {
        if(event.getSource().getEntity() instanceof LivingEntity attacker && attacker.hasEffect(ModEffects.TIME_STOP.get())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event)
    {
        LivingEntity entity = event.getEntity();
        Entity source = event.getSource().getEntity();
        float amount = event.getAmount();

        if(!entity.getLevel().isClientSide())
        {
            // Tinkers' tools with Guerk parts do this in their Hungry modifier.
            if(source instanceof LivingEntity attacker && ModItems.hasFoodLeech(attacker.getMainHandItem()))
            {
                foodLeech(attacker, entity, ModItems.GUERK_FOOD_LEECH);
            }

            threeFreeze(entity, source);
            reflectDmg(entity, amount);
            applyBomb(entity, source);
            timeSkip(entity, source, event);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event)
    {
        if(!event.getEntity().getLevel().isClientSide()) refreshBomb(event.getEntity());
    }

    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event)
    {
        if(isConstipated(event.getEntity()) && event.getItem().isEdible()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event)
    {
        if(isConstipated(event.getEntity()) && event.getItem().isEdible()) event.setCanceled(true);
    }

    /**
     * Constipation: cake is eaten by clicking the block, so it isn't covered by the item events above.
     */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
    {
        Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
        if(isConstipated(event.getEntity()) && (block instanceof CakeBlock || block instanceof CandleCakeBlock))
        {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    private static boolean isConstipated(LivingEntity entity)
    {
        return entity instanceof Player && entity.hasEffect(ModEffects.CONSTIPATION.get());
    }

    /**
     * A bomb only lasts while its owner keeps it alive: within 50 blocks and still with Killer Queen's bomb placed.
     */
    private static void refreshBomb(LivingEntity entity)
    {
        if(!entity.hasEffect(ModEffects.BOMB.get())) return;

        for(Player player : entity.getLevel().getEntitiesOfClass(Player.class, entity.getBoundingBox().inflate(50)))
        {
            if(getBomb(player) && BombEffect.isBombOf(entity, player)) entity.addEffect(new MobEffectInstance(ModEffects.BOMB.get(), 20, 0, false, false, true));
        }
    }

    private static void threeFreeze(LivingEntity entity, Entity source)
    {
        if(!(source instanceof ServerPlayer player) || isStand(entity)) return;
        if(getStandType(player) != StandType.ECHOES || !standIsActive(player)) return;

        int food = player.getFoodData().getFoodLevel();
        int cost = MinecraftRequiemCommonConfig.ECHOES_ACT_3_COST.get();
        if(food >= cost)
        {
            entity.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 20, 0, false, false, true));
            if(StandManager.isSurvival(player)) player.getFoodData().setFoodLevel(food - cost);
            StandManager.playSound(entity.getLevel(), player, ModSounds.THREE_FREEZE.get(), 1f);
        }
        else
        {
            StandManager.abilityFailed(entity.getLevel(), player);
        }
    }

    private static void reflectDmg(LivingEntity entity, float amount)
    {
        if(entity instanceof Player player && getStandType(player) == StandType.HIGHWAY_TO_HELL && standIsActive(player))
        {
            LivingEntity closest = ModTickEvents.getClosest(player, 20);
            if(closest != null) closest.hurt(DamageSource.MAGIC, amount);
        }
    }

    private static void applyBomb(LivingEntity entity, Entity source)
    {
        if(source instanceof ServerPlayer player && !isStand(entity))
        {
            PlayerStand stand = PlayerStand.get(player);
            if(stand != null && stand.getStandType() == StandType.KILLER_QUEEN && stand.getStandActive() && !stand.getBomb())
            {
                BombEffect.place(entity, player);
                stand.setBomb(true);
                stand.sync(player);
            }
        }
    }

    /**
     * King Crimson: 1.5 blocks behind the attacker, looking where it looks.
     */
    private static void timeSkip(LivingEntity target, Entity source, LivingHurtEvent event)
    {
        if(source instanceof LivingEntity entity && target instanceof ServerPlayer player && player.hasEffect(ModEffects.EPITAPH.get()))
        {
            Vec3 behind = StandMath.behind(entity, 1.5);
            player.connection.teleport(behind.x, behind.y, behind.z, entity.getYRot(), entity.getXRot());
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 1, false, false, false));
            event.setCanceled(true);
            player.removeEffect(ModEffects.EPITAPH.get());
            StandManager.playSound(target.getLevel(), player, ModSounds.KING_CRIMSON.get(), 1f);
        }
    }

    /**
     * Food Leech: the attacker gains food, a hit player loses it.
     */
    public static void foodLeech(LivingEntity attacker, LivingEntity target, int food)
    {
        if(attacker instanceof Player attackerP) addFood(attackerP, food);
        if(target instanceof Player targetP)
        {
            int level = targetP.getFoodData().getFoodLevel();
            if(level - food >= 0) targetP.getFoodData().setFoodLevel(level - food);
        }
    }

    public static void addFood(Player player, int food)
    {
        int level = player.getFoodData().getFoodLevel();
        if(level + food <= 20) player.getFoodData().setFoodLevel(level + food);
    }

    static StandType getStandType(Player player)
    {
        PlayerStand stand = PlayerStand.get(player);
        return stand != null ? stand.getStandType() : StandType.UNKNOWN;
    }

    static boolean standIsActive(Player player)
    {
        PlayerStand stand = PlayerStand.get(player);
        return stand != null && stand.getStandActive();
    }

    static boolean getBomb(Player player)
    {
        PlayerStand stand = PlayerStand.get(player);
        return stand != null && stand.getStandUser() && stand.getStandType() == StandType.KILLER_QUEEN && stand.getBomb();
    }

    static boolean isStand(Entity entity)
    {
        return entity instanceof StandEntity;
    }
}
