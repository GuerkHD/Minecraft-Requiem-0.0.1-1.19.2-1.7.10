package net.guerkhd.minecraftrequiem.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.IEventListener;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/** Tests, die gegen master UND gegen die gefixte Fassung laufen. Assertions = erwartetes Verhalten nach dem Fix. */
@GameTestHolder(MinecraftRequiem.MOD_ID)
@PrefixGameTestTemplate(false)
public class BugReproTests
{
    static final Logger LOG = LogUtils.getLogger();

    static FakePlayer player(GameTestHelper helper, String name)
    {
        FakePlayer p = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 pos = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.setPos(pos.x, pos.y, pos.z);
        return p;
    }

    static void check(GameTestHelper helper, boolean ok, String message) { if(!ok) throw new net.minecraft.gametest.framework.GameTestAssertException(message); }

    static void report(String test, String text) { LOG.info("REQUIEM-TEST {}: {}", test, text); }

    // Fehler 3: Stand nach dem Tod. Gleiche Reihenfolge wie PlayerList.respawn: remove() (invalidiert Caps), dann restoreFrom (feuert Clone).
    @GameTest(template = "empty")
    public static void f03_clone_keeps_stand(GameTestHelper helper)
    {
        FakePlayer old = player(helper, "requiem_old");
        old.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(s -> { s.makeStandUser(); s.setStandID(7); });
        old.remove(Entity.RemovalReason.DISCARDED);
        FakePlayer fresh = player(helper, "requiem_new");
        fresh.restoreFrom(old, false);
        boolean user = fresh.getCapability(PlayerStandProvider.PLAYER_STAND).map(PlayerStand::getStandUser).orElse(false);
        int id = fresh.getCapability(PlayerStandProvider.PLAYER_STAND).map(PlayerStand::getStandID).orElse(-1);
        report("f03", "nach Respawn: standUser=" + user + ", standID=" + id);
        check(helper, user && id == 7, "Stand nach dem Tod verloren (standUser=" + user + ", standID=" + id + ")");
        helper.succeed();
    }

    // Fehler 7 (Korrektur): ServerPlayer.moveTo(Vec3) schickt in 1.19.2 selbst ein Teleport-Paket.
    @GameTest(template = "empty")
    public static void f07_moveto_sends_teleport(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        net.minecraft.server.level.ServerPlayer p = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "requiem_move"), null);
        new ServerGamePacketListenerImpl(level.getServer(), new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), p);
        Vec3 start = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.setPos(start.x, start.y, start.z);
        try
        {
            Field awaiting = ServerGamePacketListenerImpl.class.getDeclaredField("awaitingPositionFromClient");
            awaiting.setAccessible(true);
            check(helper, awaiting.get(p.connection) == null, "schon vor moveTo ein Teleport offen");
            p.moveTo(helper.absoluteVec(new Vec3(3.5, 1, 3.5)));
            Object pending = awaiting.get(p.connection);
            report("f07", "nach moveTo(Vec3) wartet der Server auf die Teleport-Bestaetigung des Clients bei " + pending);
            check(helper, pending != null, "moveTo hat kein Teleport-Paket ausgeloest");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }

    // Fehler 15: Guerkblock essen, bis die Verstopfung (80 %) kommt. Ruft dieselbe Kette auf wie LivingEntity.updatingUsingItem.
    @GameTest(template = "empty")
    public static void f15_eat_guerk_block(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_eater");
        try
        {
            Method complete = LivingEntity.class.getDeclaredMethod("completeUsingItem");
            complete.setAccessible(true);
            int bites = 0;
            while(bites < 50 && !p.hasEffect(ModEffects.CONSTIPATION.get()))
            {
                p.getFoodData().setFoodLevel(0);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.GUERK_BLOCK.get().asItem()));
                p.startUsingItem(InteractionHand.MAIN_HAND);
                check(helper, p.isUsingItem(), "Guerkblock laesst sich nicht essen");
                bites++;
                try { complete.invoke(p); }
                catch(InvocationTargetException e)
                {
                    report("f15", "Absturz beim " + bites + ". Guerkblock: " + e.getCause());
                    helper.fail("Absturz beim Essen: " + e.getCause());
                    return;
                }
            }
            report("f15", "verstopft nach " + bites + " Guerkbloecken, keine Exception");
            check(helper, p.hasEffect(ModEffects.CONSTIPATION.get()), "nach 50 Bloecken nie verstopft");

            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.APPLE));
            p.startUsingItem(InteractionHand.MAIN_HAND);
            report("f15", "Apfel mit Verstopfung: isUsingItem=" + p.isUsingItem());
            check(helper, !(p.isUsingItem()), "Apfel trotz Verstopfung");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }

    // Fehler 15, Kuchen: Rechtsklick wie vom Client, über ServerPlayerGameMode (feuert RightClickBlock).
    @GameTest(template = "empty")
    public static void f15_cake_blocked(GameTestHelper helper)
    {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, Blocks.CAKE);
        BlockPos abs = helper.absolutePos(rel);
        FakePlayer p = player(helper, "requiem_cake");
        p.getFoodData().setFoodLevel(0);
        p.addEffect(new MobEffectInstance(ModEffects.CONSTIPATION.get(), 600));
        p.gameMode.useItemOn(p, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
        int bites = helper.getLevel().getBlockState(abs).getValue(CakeBlock.BITES);
        report("f15c", "Kuchenstuecke gegessen trotz Verstopfung: " + bites + ", Hunger jetzt " + p.getFoodData().getFoodLevel());
        check(helper, bites == 0, "Kuchen trotz Verstopfung gegessen");
        helper.succeed();
    }

    // Fehler 6: Ein Huhn in der Luft muss im Zeitstopp haengen bleiben.
    @GameTest(template = "empty")
    public static void f06_time_stop_freezes(GameTestHelper helper)
    {
        Chicken chicken = helper.spawn(EntityType.CHICKEN, new Vec3(2.5, 4, 2.5));
        double y0 = chicken.getY();
        chicken.addEffect(new MobEffectInstance(ModEffects.TIME_STOP.get(), 60, 0, false, false, true));
        helper.runAfterDelay(20, () ->
        {
            double drop = y0 - chicken.getY();
            report("f06", String.format("Huhn nach 20 Ticks Zeitstopp um %.3f Bloecke gesunken", drop));
            check(helper, Math.abs(drop) < 0.01, String.format("Huhn sinkt im Zeitstopp (%.3f Bloecke)", drop));
            helper.succeed();
        });
    }

    // Fehler 11: Green Day (Staerke 0, also an der Oberflaeche) darf fremdes Gift nicht entfernen.
    @GameTest(template = "empty")
    public static void f11_green_day_keeps_foreign_poison(GameTestHelper helper)
    {
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(2.5, 1, 2.5));
        pig.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 0));
        pig.addEffect(new MobEffectInstance(ModEffects.GREEN_DAY.get(), 100, 0));
        helper.runAfterDelay(5, () ->
        {
            MobEffectInstance poison = pig.getEffect(MobEffects.POISON);
            report("f11", "fremdes Gift nach 5 Ticks Green Day: " + (poison == null ? "weg" : poison.getDuration() + " Ticks uebrig"));
            check(helper, poison != null, "Green Day hat fremdes Gift entfernt");
            helper.succeed();
        });
    }

    // Fehler 14: Verstopfung muss schaedlich sein.
    @GameTest(template = "empty")
    public static void f14_constipation_harmful(GameTestHelper helper)
    {
        MobEffectCategory cat = ModEffects.CONSTIPATION.get().getCategory();
        report("f14", "Kategorie der Verstopfung: " + cat);
        check(helper, cat == MobEffectCategory.HARMFUL, "Verstopfung ist " + cat);
        helper.succeed();
    }

    // Fehler 19: Ein Zombie (wie der heutige Stand) neben dem Bett verhindert das Schlafen.
    @GameTest(template = "empty")
    public static void f19_zombie_blocks_bed(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        level.setDayTime(18000);
        BlockPos head = new BlockPos(2, 1, 2);
        helper.setBlock(head, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.HEAD));
        helper.setBlock(head.south(), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.FOOT));
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new Vec3(4.5, 1, 4.5));
        zombie.setNoAi(true);
        zombie.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 3600, 0, false, false));
        FakePlayer p = player(helper, "requiem_sleeper");
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 1, 3.5));
        p.setPos(at.x, at.y, at.z);
        helper.runAfterDelay(2, () -> // isDay() folgt setDayTime erst im naechsten Tick
        {
            var result = p.startSleepInBed(helper.absolutePos(head));
            report("f19", "Schlafen mit unsichtbarem Zombie daneben: " + result.left().map(Object::toString).orElse("geschlafen"));
            check(helper, result.left().map(r -> r.toString().equals("NOT_SAFE")).orElse(false), "Zombie hat das Bett nicht blockiert: " + result);
            p.stopSleeping();
            helper.succeed();
        });
    }

    // Fehler 15, Diagnose: Finish-Event direkt abschicken und mitschreiben, wer es empfaengt.
    @GameTest(template = "empty")
    public static void f15_finish_diag(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_diag");
        p.addEffect(new MobEffectInstance(ModEffects.CONSTIPATION.get(), 300, 0));
        ItemStack stack = new ItemStack(ModBlocks.GUERK_BLOCK.get().asItem());
        LivingEntityUseItemEvent.Finish finish = new LivingEntityUseItemEvent.Finish(p, stack, 0, ItemStack.EMPTY);
        LivingEntityUseItemEvent.Start start = new LivingEntityUseItemEvent.Start(p, stack.copy(), 32);
        try
        {
            Field f = EventBus.class.getDeclaredField("busID");
            f.setAccessible(true);
            int id = f.getInt(MinecraftForge.EVENT_BUS);
            for(IEventListener l : finish.getListenerList().getListeners(id))
            {
                String name = l.toString();
                if(name.contains("guerkhd")) report("f15d", "Finish-Listener: " + name);
            }
        }
        catch(ReflectiveOperationException e) { report("f15d", "busID nicht lesbar: " + e); }
        report("f15d", "isCancelable Finish=" + finish.isCancelable() + ", Start=" + start.isCancelable()
                + "; essbar=" + stack.isEdible() + ", verstopft=" + p.hasEffect(ModEffects.CONSTIPATION.get()));
        try
        {
            MinecraftForge.EVENT_BUS.post(finish);
            report("f15d", "Finish gepostet ohne Exception");
        }
        catch(Throwable t) { report("f15d", "Finish-Post wirft: " + t); }
        MinecraftForge.EVENT_BUS.post(start);
        report("f15d", "Start abgebrochen=" + start.isCanceled());
        helper.succeed();
    }

    // Fehler 6, laufende Mobs: zwei Zombies laufen dieselbe Strecke, einer im Zeitstopp.
    static Zombie walker(GameTestHelper helper, double z)
    {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new Vec3(0.5, 1, z));
        zombie.setSilent(true);
        return zombie;
    }

    static void walkEast(GameTestHelper helper, Zombie zombie, double z)
    {
        Vec3 goal = helper.absoluteVec(new Vec3(5.5, 1, z));
        if(zombie.getNavigation().isDone()) zombie.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
    }

    static double horizontal(Entity e, Vec3 from)
    {
        double dx = e.getX() - from.x, dz = e.getZ() - from.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    // Alle Callbacks vorab registrieren: GameTestInfo iteriert ueber seine Tick-Map,
    // neue Eintraege aus einem laufenden Callback heraus koennen sie zerlegen.
    @GameTest(template = "empty")
    public static void f06_time_stop_walking(GameTestHelper helper)
    {
        Zombie free = walker(helper, 1.5);
        Zombie stopped = walker(helper, 4.5);
        Vec3[] start = new Vec3[2];
        boolean[] hadPath = new boolean[1];
        helper.onEachTick(() ->
        {
            long t = helper.getTick();
            if(t >= 10 && t <= 40) { walkEast(helper, free, 1.5); walkEast(helper, stopped, 4.5); }
        });
        helper.runAtTickTime(10, () -> check(helper, free.isOnGround() && stopped.isOnGround(), "Zombies nicht gelandet"));
        helper.runAtTickTime(15, () -> // beide laufen schon, mit Pfad; jetzt bleibt fuer einen die Zeit stehen
        {
            start[0] = free.position();
            start[1] = stopped.position();
            hadPath[0] = !stopped.getNavigation().isDone();
            stopped.addEffect(new MobEffectInstance(ModEffects.TIME_STOP.get(), 200, 0, false, false, true));
        });
        helper.runAtTickTime(35, () ->
        {
            double a = horizontal(free, start[0]), b = horizontal(stopped, start[1]);
            report("f06w", String.format("20 Ticks (Pfad vorher: %s): freier Zombie %.2f Bloecke, Zombie im Zeitstopp %.2f Bloecke (%.0f %%), boden=%s",
                    hadPath[0], a, b, a > 0 ? 100 * b / a : 0, stopped.isOnGround()));
            check(helper, a > 0.5, String.format("freier Zombie laeuft nicht (%.2f)", a));
            check(helper, b < 0.05, String.format("Zombie kriecht im Zeitstopp (%.2f Bloecke)", b));
            helper.succeed();
        });
    }

    // Fehler 4: Ein echter Server-Tick des Spielers (doTick feuert PlayerTickEvent mit START und END).
    // Highway to Hell markiert dabei das naechste Lebewesen; jede Markierung ist ein addEffect(GLOWING).
    @GameTest(template = "empty")
    public static void f04_player_tick_once(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        net.minecraft.server.level.ServerPlayer p = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "requiem_ticker"), null);
        new ServerGamePacketListenerImpl(level.getServer(), new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), p);
        Vec3 at = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.setPos(at.x, at.y, at.z);
        p.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(s -> { s.makeStandUser(); s.setStandID(6); s.activateStand(); });
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(3.5, 1, 1.5));
        pig.setNoAi(true);
        int[] marks = new int[1];
        java.util.function.Consumer<net.minecraftforge.event.entity.living.MobEffectEvent.Added> counter = e ->
        {
            if(e.getEntity() == pig && e.getEffectInstance().getEffect() == MobEffects.GLOWING) marks[0]++;
        };
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.event.entity.living.MobEffectEvent.Added.class, counter);
        try { p.doTick(); }
        finally { MinecraftForge.EVENT_BUS.unregister(counter); }
        report("f04", "Markierungen auf dem Schwein in einem Spieler-Tick: " + marks[0]);
        check(helper, marks[0] == 1, "Spieler-Tick-Handler lief " + marks[0] + "-mal in einem Tick");
        helper.succeed();
    }

    // Fehler 5: Was der Server beim Login mit der Kanalversion eines Clients macht (NetworkInstance.tryClientVersionOnServer).
    @GameTest(template = "empty")
    public static void f05_channel_version(GameTestHelper helper)
    {
        try
        {
            Class<?> registry = Class.forName("net.minecraftforge.network.NetworkRegistry");
            Method find = registry.getDeclaredMethod("findTarget", net.minecraft.resources.ResourceLocation.class);
            find.setAccessible(true);
            java.util.Optional<?> channel = (java.util.Optional<?>) find.invoke(null, new net.minecraft.resources.ResourceLocation(MinecraftRequiem.MOD_ID, "messages"));
            check(helper, channel.isPresent(), "Kanal minecraftrequiem:messages nicht gefunden");
            Object instance = channel.get();
            Method own = instance.getClass().getDeclaredMethod("getNetworkProtocolVersion");
            Method tryClient = instance.getClass().getDeclaredMethod("tryClientVersionOnServer", String.class);
            own.setAccessible(true); tryClient.setAccessible(true);
            String version = (String) own.invoke(instance);
            boolean acceptsOwn = (boolean) tryClient.invoke(instance, version);
            boolean acceptsOther = (boolean) tryClient.invoke(instance, "3");
            report("f05", "Kanalversion " + version + "; Client mit derselben Version angenommen: " + acceptsOwn + ", Client mit \"3\" angenommen: " + acceptsOther);
            check(helper, acceptsOwn && !acceptsOther, "Server nimmt fremde Kanalversion an");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }
}
