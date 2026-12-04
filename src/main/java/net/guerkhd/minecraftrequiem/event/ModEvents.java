package net.guerkhd.minecraftrequiem.event;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.effect.BombEffect;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.item.Custom.StandArrowItem;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.*;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraftforge.fml.LogicalSide;

import java.util.List;

import static net.guerkhd.minecraftrequiem.stand.StandMath.behind;

@Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID)
public class ModEvents
{
    //private static double x = random() / 2;
    //private static double z = random() / 2;

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event)
    {
        if(event.getObject() instanceof Player)
        {
            if(!event.getObject().getCapability(PlayerStandProvider.PLAYER_STAND).isPresent())
            {
                event.addCapability(new ResourceLocation(MinecraftRequiem.MOD_ID, "properties"), new PlayerStandProvider());
            }
        }
    }

    //SNIPPET:03
    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event)
    {
        // Bei der Rückkehr aus dem End sind die Daten noch da (Forge-Doku), nur der Tod löscht sie.
        if(!event.isWasDeath()) return;

        Player original = event.getOriginal();
        original.reviveCaps(); // die Caps des toten Spielers sind schon invalidiert
        original.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(oldStore ->
            event.getEntity().getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(newStore ->
                newStore.copyFrom(oldStore)));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event)
    {
        event.register(PlayerStand.class);
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event)
    {
        if(!event.getLevel().isClientSide())
        {
            if(event.getEntity() instanceof ServerPlayer player)
            {
                player.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(stand -> stand.sync(player));
            }
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event)
    {
        List<Component> tooltips = event.getToolTip();

        if(isGuerkItem(event.getItemStack().getItem()))
        {
            tooltips.add(getIntex(tooltips.size()), Component.translatable("message.minecraftrequiem.food_leech").withStyle(ChatFormatting.DARK_GREEN));
        }
    }

    @SubscribeEvent
    public static void onItemPickup(PlayerEvent.ItemPickupEvent event)
    {
        Player player = event.getEntity();
        String name = player.getName().getString();
        Level level = player.getLevel();
        Item item = event.getStack().getItem();

        if(!level.isClientSide() && name.equals("Knorke75") && item.equals(Items.DIAMOND))
        {
            level.playSound(null
                    , player.getOnPos()
                    , SoundEvents.CREEPER_PRIMED
                    , SoundSource.VOICE
                    , 8f
                    , level.random.nextFloat() * 0.1f + 0.9f);
        }
    }

    //SNIPPET:T1
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event)
    {
        // Wer in der angehaltenen Zeit steht, trifft nichts: kein Schlag, kein Pfeil, kein Feuerball.
        if(event.getSource().getEntity() instanceof LivingEntity attacker && attacker.hasEffect(ModEffects.TIME_STOP.get()))
            event.setCanceled(true);
    }
    //END

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event)
    {
        LivingEntity entity = event.getEntity();
        Entity source = event.getSource().getEntity();
        float amount = event.getAmount();

        if(!entity.getLevel().isClientSide())
        {
            if(source instanceof LivingEntity livingSource && isGuerkItem(livingSource.getMainHandItem().getItem()))
            {
                foodLeech(livingSource, entity, 1);
            }

            threeFreeze(entity, source);
            reflectDmg(entity, amount);
            applyBomb(entity, source);
            timeSkip(entity, source, event);
        }
    }

    //SNIPPET:05a
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if(event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        ServerPlayer player = (ServerPlayer) event.player;
        PlayerStand stand = player.getCapability(PlayerStandProvider.PLAYER_STAND).orElse(null);
        if(stand == null) return;

        refreshThreeFreeze(player);
        greenDay(player);
        glowClosest(player);
        checkBomb(player, stand);
        refreshFireResistance(player, stand);
        ensureStandEntity(player, stand);
    }

    //SNIPPET:11
    private static void checkBomb(ServerPlayer player, PlayerStand stand)
    {
        // im (einmal pro Tick laufenden) Server-PlayerTick
        if(stand.getBomb() && player.tickCount % 10 == 0)
        {
            boolean anyLeft = !player.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(50),
                    e -> BombEffect.isBombOf(e, player)).isEmpty();
            if(!anyLeft) { stand.setBomb(false); stand.sync(player); }
        }
    }

    //SNIPPET:14
    private static void refreshFireResistance(ServerPlayer player, PlayerStand stand)
    {
        if(stand.getStandActive() && stand.getStandType() == StandType.MAGICIANS_RED)
        {
            MobEffectInstance fire = player.getEffect(MobEffects.FIRE_RESISTANCE);
            if(fire == null || fire.getDuration() < 1200)
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 36000, 0, false, false, true));
        }
    }

    //SNIPPET:24
    // im Server-PlayerTick (Phase.END)
    public static void ensureStandEntity(ServerPlayer player, PlayerStand stand)
    {
        boolean wanted = stand.getStandUser() && stand.getStandActive() && stand.getStandType().hasStandEntity();
        StandEntity entity = stand.getStandEntity(); // transientes Feld, nicht in saveNBTData

        if(!wanted) { if(entity != null) entity.discard(); stand.setStandEntity(null); return; }

        if(entity == null || entity.isRemoved() || entity.level != player.level)
        {
            if(entity != null) entity.discard();
            StandEntity fresh = StandEntity.create(player, stand.getStandType());
            player.level.addFreshEntity(fresh);
            stand.setStandEntity(fresh);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event)
    {
        LivingEntity entity = event.getEntity();

        if(!entity.getLevel().isClientSide())
        {
            refreshBomb(entity);
        }
    }

    //SNIPPET:16
    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event)
    {
        if(isConstipated(event.getEntity()) && event.getItem().isEdible()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) // Verstopfung mitten im Essen
    {
        if(isConstipated(event.getEntity()) && event.getItem().isEdible()) event.setCanceled(true);
    }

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

    private static int getStandID(Player player)
    {
        return player.getCapability(PlayerStandProvider.PLAYER_STAND)
                .map(PlayerStand::getStandID)
                .orElse(10);
    }

    private static boolean standIsActive(Player player)
    {
        return player.getCapability(PlayerStandProvider.PLAYER_STAND)
                .map(PlayerStand::getStandActive)
                .orElse(false);
    }

    private static boolean getBomb(Player player)
    {
        return player.getCapability(PlayerStandProvider.PLAYER_STAND)
                .map(PlayerStand::getBomb)
                .orElse(false);
    }

    private static double getMaxY(Player player)
    {
        return player.getCapability(PlayerStandProvider.PLAYER_STAND)
                .map(PlayerStand::getMaxY)
                .orElse(player.getY());
    }

    private static void refreshBomb(LivingEntity entity)
    {
        if(entity.hasEffect(ModEffects.BOMB.get()))
        {
            List<Player> list = entity.getLevel().getEntitiesOfClass(Player.class, entity.getBoundingBox().inflate(50));

            for(Player player : list)
            {
                if(keepsBombsAlive(player) && BombEffect.isBombOf(entity, player)) entity.addEffect(new MobEffectInstance(ModEffects.BOMB.get(), 20, 0, false, false, true));
            }
        }

        if(entity instanceof Turtle turtle && turtle.hasCustomName() && turtle.getCustomName().getString().equals("Sheer Heart Attack") && !turtle.hasEffect(ModEffects.BOMB.get()))
        {
            turtle.remove(Entity.RemovalReason.DISCARDED);
        }
    }

    //SNIPPET:12
    private static boolean keepsBombsAlive(Player player)
    {
        return player.getCapability(PlayerStandProvider.PLAYER_STAND)
                .map(s -> s.getStandUser() && s.getStandType() == StandType.KILLER_QUEEN && s.getBomb())
                .orElse(false);
    }

    private static void greenDay(Player player)
    {
        if(player.hasEffect(ModEffects.GREEN_DAY.get()))
        {
            double down = getMaxY(player) - player.getY();
            //SNIPPET:13a
            // ModEvents.greenDay: nur ersetzen, wenn sich die Stärke ändert
            int amplifier = down > 0 ? (int) Math.min(5, Math.round(down)) : 0;
            MobEffectInstance effect = player.getEffect(ModEffects.GREEN_DAY.get());
            if(effect.getAmplifier() != amplifier)
            {
                int duration = effect.getDuration();
                player.removeEffect(ModEffects.GREEN_DAY.get());
                player.addEffect(new MobEffectInstance(ModEffects.GREEN_DAY.get(), duration, amplifier, true, true, true));
            }
        }
    }

    private static void threeFreeze(LivingEntity entity, Entity source)
    {
        if(source instanceof ServerPlayer player && getStandID(player) == 5 && standIsActive(player) && player.getFoodData().getFoodLevel() >= MinecraftRequiemCommonConfig.ECHOS_ACT_3_COST.get() && !isStand(entity))
        {
            entity.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 20, 0, false, false, true));
            if(player.gameMode.isSurvival()) player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() - MinecraftRequiemCommonConfig.ECHOS_ACT_3_COST.get());
            entity.getLevel().playSound(null
                    , player.getOnPos()
                    , ModSounds.THREE_FREEZE.get()
                    , SoundSource.PLAYERS
                    , 1f
                    , entity.getLevel().random.nextFloat() * 0.1f + 0.9f);
        }
        else if(source instanceof ServerPlayer player && getStandID(player) == 5 && standIsActive(player) && player.getFoodData().getFoodLevel() < MinecraftRequiemCommonConfig.ECHOS_ACT_3_COST.get() && !isStand(entity))
        {
            entity.getLevel().playSound(null
                    , player.getOnPos()
                    , SoundEvents.PLAYER_BURP
                    , SoundSource.PLAYERS
                    , 1f
                    , entity.getLevel().random.nextFloat() * 0.1f + 0.9f);
        }
    }

    private static void refreshThreeFreeze(Player player)
    {
        if(getStandID(player) == 5 && standIsActive(player))
        {
            List<LivingEntity> list = player.getLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5));
            list.remove(player);

            for(LivingEntity ent : list)
            {
                if(ent.hasEffect(ModEffects.THREE_FREEZE.get()))
                {
                    //Vec3 pos = event.player.getPosition(1f);
                    ent.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 20, 0, false, false, true));
                    //event.player.getLevel().addParticle(ParticleTypes.LAVA, pos.x, pos.y, pos.z, 0, 0.7, 0);
                }
            }
        }
    }

    private static void reflectDmg(LivingEntity entity, float amount)
    {
        //Player List
        if(entity instanceof Player player && getStandID(player) == 6 && standIsActive(player))
        {
            List<LivingEntity> list = entity.getLevel().getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(20));
            list.remove(player);
            list.removeIf(e -> e instanceof StandEntity || isHeartAttack(e));

            if(!list.isEmpty()) getClosest(list, player).hurt(DamageSource.MAGIC, amount);
        }
    }

    private static void glowClosest(Player player)
    {
        //Player List
        if(getStandID(player) == 6 && standIsActive(player))
        {
            List<LivingEntity> list = player.getLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(20));
            list.remove(player);
            list.removeIf(e -> e instanceof StandEntity || isHeartAttack(e));

            if(!list.isEmpty()) getClosest(list, player).addEffect(new MobEffectInstance(MobEffects.GLOWING, 10, 0, false, false));
        }
    }

    private static void applyBomb(LivingEntity entity, Entity source)
    {
        if(source instanceof ServerPlayer player && getStandID(player) == 7 && standIsActive(player) && !getBomb(player) && !isStand(entity))
        {
            BombEffect.place(entity, player);

            player.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(stand ->
            {
                stand.setBomb(true);
                stand.sync(player);
            });
        }
    }

    private static void timeSkip(LivingEntity target, Entity source, LivingHurtEvent event)
    {
        if(source instanceof LivingEntity entity && target instanceof ServerPlayer player && player.hasEffect(ModEffects.EPITAPH.get()))
        {
            //SNIPPET:09b
            // King Crimson: hinter den Angreifer, mit dessen Blickrichtung
            Vec3 behind = behind(entity, 1.5);
            player.connection.teleport(behind.x, behind.y, behind.z, entity.getYRot(), entity.getXRot());
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 1, false, false, false));
            event.setCanceled(true);
            if(player.hasEffect(ModEffects.EPITAPH.get())) player.removeEffect(ModEffects.EPITAPH.get());

            target.getLevel().playSound(null
                    , player.getOnPos()
                    , ModSounds.KING_CRIMSON.get()
                    , SoundSource.PLAYERS
                    , 1f
                    , target.getLevel().random.nextFloat() * 0.1f + 0.9f);
        }
    }

    private static boolean isGuerkItem(Item item)
    {
        if(item.equals(ModItems.GUERK_SWORD.get()) || item.equals(ModItems.GUERK_PICKAXE.get()) || item.equals(ModItems.GUERK_AXE.get()) || item.equals(ModItems.GUERK_SHOVEL.get()) || item.equals(ModItems.GUERK_HOE.get()))
        {
            return true;
        }
        else return false;
    }

    /** Sheer Heart Attack, die unverwundbare Schildkroete aus AbilityC2SPacket. */
    private static boolean isHeartAttack(Entity entity)
    {
        return entity instanceof Turtle turtle && turtle.hasCustomName() && turtle.getCustomName().getString().equals("Sheer Heart Attack");
    }

    private static boolean isStand(LivingEntity entity)
    {
        return entity instanceof StandEntity;
    }

    public static void foodLeech(LivingEntity attacker, LivingEntity target, int food)
    {
        if(attacker instanceof Player attackerP)
        {
            if(attackerP.getFoodData().getFoodLevel() + food <= 20) attackerP.getFoodData().setFoodLevel(attackerP.getFoodData().getFoodLevel() + food);
        }
        if(target instanceof Player targetP)
        {
            if(targetP.getFoodData().getFoodLevel() - food >= 0) targetP.getFoodData().setFoodLevel(targetP.getFoodData().getFoodLevel() - food);
        }
    }

    private static Vec3 behindTP(LivingEntity target, LivingEntity traveler, double yOffset)
    {
        Vec3 pos = target.getViewVector(1f);
        pos = pos.multiply(1.5, 0, 1.5);
        pos = pos.reverse();
        //pos = pos.add(x, 0, z);
        Vec3 play = new Vec3(target.getPosition(1f).x, target.getPosition(1f).y + yOffset, target.getPosition(1f).z);
        pos = play.add(pos);
        //pos = pos.subtract(traveler.getPosition(1f));

        return pos;
    }

    private static Vec3 behindMove(LivingEntity target, LivingEntity traveler, double yOffset)
    {
        Vec3 pos = target.getViewVector(1f);
        pos = pos.multiply(1.5, 0, 1.5);
        pos = pos.reverse();
        //pos = pos.add(x, 0, z);
        Vec3 play = new Vec3(target.getPosition(1f).x, target.getPosition(1f).y + yOffset, target.getPosition(1f).z);
        pos = play.add(pos);
        pos = pos.subtract(traveler.getPosition(1f));

        if(pos.add(traveler.getPosition(1f)).distanceToSqr(target.getPosition(1f)) < 0.5)
        {
            return pos.subtract(0.7, 0, 0.7);
        }
        return pos;
    }

    //Player List
    private static LivingEntity getClosest(List<LivingEntity> list, LivingEntity user)
    {
        LivingEntity closest = list.get(0);

        for(LivingEntity livingEntity : list)
        {
            if(livingEntity.position().distanceToSqr(user.position()) < closest.position().distanceToSqr(user.position()))
            {
                closest = livingEntity;
            }
        }

        return closest;
    }

    private static int getIntex(int size)
    {
        if(size > 5) size = 5;
        return size;
    }
}
