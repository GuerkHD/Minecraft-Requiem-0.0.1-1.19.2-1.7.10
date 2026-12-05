package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.effect.BombEffect;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.SheerHeartAttack;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent;

import java.util.List;

/**
 * The ability key (AbilityC2SPacket). All abilities but Highway to Hell's cost food.
 */
public class StandAbilities
{
    public static void useAbility(ServerPlayer player)
    {
        ServerLevel level = player.getLevel();
        PlayerStand stand = PlayerStand.get(player);
        if(stand == null || !stand.getStandUser() || !stand.getStandActive()) return;

        // During the cooldown the key does nothing at all.
        long now = level.getGameTime();
        if(now < stand.getNextAbility()) return;
        stand.setNextAbility(now + MinecraftRequiemCommonConfig.ABILITY_COOLDOWN.get());

        StandType standType = stand.getStandType();
        int food = player.getFoodData().getFoodLevel();
        int cost = 0;

        switch(standType)
        {
            case THE_WORLD:
                cost = MinecraftRequiemCommonConfig.THE_WORLD_COST.get();

                if(food >= cost)
                {
                    Vec3 theWorld = pick(player, 20);
                    player.teleportTo(theWorld.x, theWorld.y, theWorld.z);
                    standSound(level, player, standType, true);

                    for(LivingEntity ent : livingEntitiesAround(player, 10))
                    {
                        ent.addEffect(new MobEffectInstance(ModEffects.TIME_STOP.get(), 20, 0, false, false, true));
                    }
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            case D4C:
                cost = MinecraftRequiemCommonConfig.D4C_COST.get();

                if(food >= cost && level.dimension() != Level.OVERWORLD)
                {
                    standSound(level, player, standType, true);

                    ServerLevel overworld = player.server.overworld();
                    BlockPos spawn = overworld.getSharedSpawnPos();
                    int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING, spawn.getX(), spawn.getZ());
                    player.teleportTo(overworld, spawn.getX() + 0.5, y, spawn.getZ() + 0.5, player.getYRot(), player.getXRot());
                }
                else if(food >= MinecraftRequiemCommonConfig.THE_WORLD_COST.get())
                {
                    cost = MinecraftRequiemCommonConfig.THE_WORLD_COST.get();
                    chorusTeleport(level, player);
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            case MAGICIANS_RED:
                cost = MinecraftRequiemCommonConfig.MAGICIANS_RED_COST.get();

                if(food >= cost)
                {
                    standSound(level, player, standType, true);
                    shootFireball(level, player);
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            case C_MOON:
                cost = MinecraftRequiemCommonConfig.C_MOON_COST.get();

                if(food >= cost)
                {
                    standSound(level, player, standType, true);

                    for(LivingEntity ent : livingEntitiesAround(player, 15))
                    {
                        ent.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 9, false, false, false));
                    }
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            case WEATHER_REPORT:
                cost = MinecraftRequiemCommonConfig.WEATHER_REPORT_COST.get();

                if(food >= cost)
                {
                    standSound(level, player, standType, true);

                    if(level.isThundering())
                    {
                        LightningBolt lightningBolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
                        lightningBolt.moveTo(pick(player, 30));
                        level.addFreshEntity(lightningBolt);
                    }
                    else
                    {
                        level.setWeatherParameters(0, 1200, true, true);
                    }
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            case ECHOES:
                // Act 3 works on hit, see ModEvents.
                break;
            case HIGHWAY_TO_HELL:
                // Hurts the user; the damage is then reflected onto the closest entity (ModEvents).
                // Not as a player attack: that one is blocked with PvP off, and the user's own hit counted as one with a
                // Guerk tool (Food Leech).
                player.hurt(DamageSource.GENERIC, highwayToHellDamage(player));
                break;
            case KILLER_QUEEN:
                cost = MinecraftRequiemCommonConfig.KILLER_QUEEN_COST.get();

                if(player.isCrouching() && !stand.getBomb())
                {
                    spawnHeartAttack(level, player, stand);
                    cost = 0;
                }
                else
                {
                    cost = bomb(level, player, stand, food, cost);
                }
                break;
            case KING_CRIMSON:
                cost = MinecraftRequiemCommonConfig.KING_CRIMSON_COST.get();

                if(food >= cost)
                {
                    player.addEffect(new MobEffectInstance(ModEffects.EPITAPH.get(), 100, 0, false, false, true));
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            case GREEN_DAY:
                cost = MinecraftRequiemCommonConfig.GREEN_DAY_COST.get();

                if(food >= cost)
                {
                    List<ServerPlayer> list = level.getEntitiesOfClass(ServerPlayer.class, player.getBoundingBox().inflate(15));
                    list.remove(player);

                    for(ServerPlayer play : list)
                    {
                        PlayerStand playStand = PlayerStand.get(play);
                        if(playStand != null)
                        {
                            playStand.setMaxY(play.getY());
                            playStand.sync(play);
                        }

                        // The mold shows: green particles (ModEffects).
                        play.addEffect(new MobEffectInstance(ModEffects.GREEN_DAY.get(), 500, 0, false, true, true));
                    }

                    for(Monster mob : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(15)))
                    {
                        mob.addEffect(new MobEffectInstance(MobEffects.POISON, 500, 0));
                    }

                    standSound(level, player, standType, true);
                }
                else
                {
                    cost = 0;
                    standSound(level, player, standType, false);
                }
                break;
            default:
                break;
        }

        if(cost != 0 && StandManager.isSurvival(player)) player.getFoodData().setFoodLevel(food - cost);
    }

    /**
     * Living entities around the player, without the player and without stands.
     */
    private static List<LivingEntity> livingEntitiesAround(ServerPlayer player, double range)
    {
        return player.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                entity -> entity != player && !(entity instanceof StandEntity));
    }

    /**
     * Where the player looks, at most `range` blocks away. On a block, the spot in front of the face that was hit,
     * so The World doesn't end up inside the block; below a ceiling one further down, so there is room for the head.
     */
    private static Vec3 pick(ServerPlayer player, double range)
    {
        HitResult hit = player.pick(range, 1f, false);
        if(hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK)
        {
            BlockPos feet = blockHit.getBlockPos().relative(blockHit.getDirection());
            if(blockHit.getDirection() == Direction.DOWN) feet = feet.below();
            return Vec3.atBottomCenterOf(feet);
        }
        return hit.getLocation();
    }

    private static void standSound(ServerLevel level, ServerPlayer player, StandType standType, boolean success)
    {
        if(!success)
        {
            StandManager.abilityFailed(level, player);
            return;
        }

        SoundEvent sound = sound(standType);
        if(sound != null) StandManager.playSound(level, player, sound, 1f);
    }

    private static SoundEvent sound(StandType standType)
    {
        return switch(standType)
        {
            case THE_WORLD -> ModSounds.ZA_WARUDO.get();
            case D4C -> SoundEvents.WARDEN_EMERGE;
            case MAGICIANS_RED -> SoundEvents.CHICKEN_DEATH;
            case C_MOON -> ModSounds.C_MOON.get();
            case WEATHER_REPORT -> SoundEvents.BEACON_ACTIVATE;
            case KILLER_QUEEN -> ModSounds.KILLER_QUEEN.get();
            case GREEN_DAY -> ModSounds.GREEN_DAY.get();
            default -> null;
        };
    }

    private static void shootFireball(ServerLevel level, ServerPlayer player)
    {
        Vec3 view = player.getViewVector(1f);
        LargeFireball fireball = new LargeFireball(level, player, view.x, view.y, view.z, 3);
        fireball.setPos(player.getX(), player.getEyeY(), player.getZ());
        fireball.shoot(view.x, view.y, view.z, 3f, 0f);
        level.addFreshEntity(fireball);
    }

    /**
     * D4C in the overworld: a chorus fruit teleport (same as ChorusFruitItem.finishUsingItem).
     */
    private static void chorusTeleport(ServerLevel level, ServerPlayer player)
    {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        for(int i = 0; i < 16; ++i)
        {
            double targetX = player.getX() + (player.getRandom().nextDouble() - 0.5) * 16.0;
            double targetY = Mth.clamp(player.getY() + (player.getRandom().nextInt(16) - 8), level.getMinBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight() - 1);
            double targetZ = player.getZ() + (player.getRandom().nextDouble() - 0.5) * 16.0;
            if(player.isPassenger()) player.stopRiding();

            Vec3 from = player.position();
            level.gameEvent(GameEvent.TELEPORT, from, GameEvent.Context.of(player));
            EntityTeleportEvent.ChorusFruit event = ForgeEventFactory.onChorusFruitTeleport(player, targetX, targetY, targetZ);
            if(event.isCanceled()) return;

            if(player.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true))
            {
                level.playSound(null, x, y, z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1f, 1f);
                player.playSound(SoundEvents.CHORUS_FRUIT_TELEPORT, 1f, 1f);
                break;
            }
        }
    }

    /**
     * What Highway to Hell's ability deals to its user, and so to the target: what a fully charged left click with the
     * held item would deal to the user if they could hit themselves, worked out as the game does: the attack damage with
     * all its modifiers (the item's, Strength, Weakness, ...) plus Sharpness. No critical hit: the ability is no jump
     * attack. Weapons report their damage through the attack damage attribute, mods' weapons too.
     * Not a test swing as in 1.7.10: that one plays the swing sound and resets the attack cooldown.
     * Server only, the client knows neither the effects nor all modifiers: the HUD gets it sent (ModTickEvents.refreshHellDamage).
     */
    public static float highwayToHellDamage(ServerPlayer player)
    {
        return (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) + EnchantmentHelper.getDamageBonus(player.getMainHandItem(), player.getMobType());
    }

    private static int bomb(ServerLevel level, ServerPlayer player, PlayerStand stand, int food, int cost)
    {
        standSound(level, player, StandType.KILLER_QUEEN, true);

        if(food >= cost)
        {
            List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(50),
                    entity -> BombEffect.isBombOf(entity, player));

            for(LivingEntity ent : list)
            {
                BombEffect.remove(ent);

                if(ent instanceof SheerHeartAttack)
                {
                    level.explode(player, ent.getX(), ent.getY(), ent.getZ(), 3, MinecraftRequiemCommonConfig.HEART_ATTACK_DESTRUCTION.get());
                    ent.discard();
                }
                else
                {
                    level.explode(player, ent.getX(), ent.getY() + 1, ent.getZ(), 2, MinecraftRequiemCommonConfig.BOMB_DESTRUCTION.get());
                }
            }

            if(stand.getBomb())
            {
                stand.setBomb(false);
                stand.sync(player);
            }
        }
        else
        {
            cost = 0;
            standSound(level, player, StandType.KILLER_QUEEN, false);
        }

        return cost;
    }

    private static void spawnHeartAttack(ServerLevel level, ServerPlayer player, PlayerStand stand)
    {
        Vec3 view = player.getViewVector(1f);
        SheerHeartAttack heartAttack = SheerHeartAttack.create(level, player.position().add(view.x * 2, 0, view.z * 2), player.getYRot() + 180f);
        BombEffect.place(heartAttack, player);
        level.addFreshEntity(heartAttack);

        stand.setBomb(true);
        stand.sync(player);
    }
}
