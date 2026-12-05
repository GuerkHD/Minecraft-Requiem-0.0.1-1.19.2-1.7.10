package net.guerkhd.minecraftrequiem.gametest;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.event.ModEvents;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.guerkhd.minecraftrequiem.stand.StandMath;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;

import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.player;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.report;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.check;

/** Nur für die gefixte Fassung: benutzt StandManager, StandType, StandEntity. */
@GameTestHolder(MinecraftRequiem.MOD_ID)
@PrefixGameTestTemplate(false)
public class FixTests
{
    static PlayerStand stand(ServerPlayer p) { return p.getCapability(PlayerStandProvider.PLAYER_STAND).orElseThrow(IllegalStateException::new); }

    // Fehler 1 und 2: Stand-Pfeil entscheidet auf dem Server, XP werden serverseitig abgezogen.
    @GameTest(template = "empty")
    public static void f01_stand_arrow_server_side(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_arrow");
        p.giveExperiencePoints(2045); // genau Level 35
        int xpBefore = p.totalExperience, levelBefore = p.experienceLevel;
        var first = ModItems.STAND_ARROW.get().use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        int xpAfter = p.totalExperience;
        PlayerStand s = stand(p);
        report("f01", "erster Pfeil: " + first.getResult() + ", Stand " + s.getStandType() + ", XP " + xpBefore + " -> " + xpAfter + ", Level " + levelBefore + " -> " + p.experienceLevel);
        check(helper, s.getStandUser(), "kein Stand vergeben");
        check(helper, xpBefore - xpAfter == 1395, "XP-Abzug " + (xpBefore - xpAfter) + " statt 1395");
        p.getCooldowns().removeCooldown(ModItems.STAND_ARROW.get());
        var second = ModItems.STAND_ARROW.get().use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        report("f01", "zweiter Pfeil mit Stand: " + second.getResult() + ", XP " + p.totalExperience);
        check(helper, !(second.getResult().consumesAction()), "zweiter Pfeil trotz Stand angenommen");
        helper.succeed();
    }

    // Fehler 10 und 16: Entfernungspfeil verbraucht sich und setzt die Bombe zurück.
    @GameTest(template = "empty")
    public static void f10_remover_consumes_and_clears_bomb(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_remover");
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(StandType.KILLER_QUEEN.ordinal()); s.activateStand(); s.setBomb(true);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.REMOVER_ARROW.get()));
        ModItems.REMOVER_ARROW.get().use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        report("f10", "nach dem Entfernungspfeil: standUser=" + s.getStandUser() + ", bomb=" + s.getBomb() + ", Pfeile in der Hand=" + p.getMainHandItem().getCount());
        check(helper, !s.getStandUser() && !s.getBomb(), "Stand oder Bombe noch da");
        check(helper, p.getMainHandItem().isEmpty(), "Pfeil nicht verbraucht");
        var recipe = helper.getLevel().getRecipeManager().byKey(new ResourceLocation(MinecraftRequiem.MOD_ID, "remover_arrow"));
        report("f16", "Rezept remover_arrow geladen: " + recipe.isPresent());
        check(helper, recipe.isPresent(), "Rezept fehlt");
        helper.succeed();
    }

    // Fehler 9 und 12: Bombe ohne Ziel wird zurückgesetzt, Feuerresistenz kommt nach Milch wieder.
    @GameTest(template = "empty")
    public static void f09_f12_player_tick_helpers(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_tick");
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(StandType.MAGICIANS_RED.ordinal()); s.activateStand(); s.setBomb(true);
        try
        {
            Method checkBomb = net.guerkhd.minecraftrequiem.event.ModTickEvents.class.getDeclaredMethod("clearLostBomb", ServerPlayer.class, PlayerStand.class);
            checkBomb.setAccessible(true);
            checkBomb.invoke(null, p, s);
            report("f09", "Bombe ohne Ziel nach clearLostBomb: bomb=" + s.getBomb());
            check(helper, !(s.getBomb()), "Bomben-Flag bleibt gesetzt");
            StandManager.keepStandEffects(p, s);
            boolean first = p.hasEffect(MobEffects.FIRE_RESISTANCE);
            p.removeAllEffects(); // Milch
            StandManager.keepStandEffects(p, s);
            boolean again = p.hasEffect(MobEffects.FIRE_RESISTANCE);
            report("f12", "Feuerresistenz: gesetzt=" + first + ", nach Milch wieder da=" + again);
            check(helper, first && again, "Feuerresistenz fehlt");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }

    // Fehler 17: Die Erzader kommt jetzt allein aus dem Datapack-JSON.
    @GameTest(template = "empty")
    public static void f17_ore_from_json(GameTestHelper helper)
    {
        var access = helper.getLevel().registryAccess();
        var placed = access.registryOrThrow(Registry.PLACED_FEATURE_REGISTRY).getOptional(new ResourceLocation(MinecraftRequiem.MOD_ID, "guerk_ore_placed"));
        var configured = access.registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getOptional(new ResourceLocation(MinecraftRequiem.MOD_ID, "guerk_ore"));
        String size = configured.map(ConfiguredFeature::config).filter(c -> c instanceof OreConfiguration).map(c -> String.valueOf(((OreConfiguration) c).size)).orElse("-");
        report("f17", "placed_feature da: " + placed.isPresent() + ", configured_feature da: " + configured.isPresent() + ", Adergroesse " + size
                + ", Platzierung " + placed.map(PlacedFeature::placement).map(Object::toString).orElse("-"));
        check(helper, placed.isPresent() && "5".equals(size), "Erz-JSON nicht geladen");
        helper.succeed();
    }

    // Fehler 8/21: der Punkt hinter einem Entity hängt nicht an der Neigung.
    @GameTest(template = "empty")
    public static void f08_behind_ignores_pitch(GameTestHelper helper)
    {
        Zombie z = helper.spawn(EntityType.ZOMBIE, new Vec3(2.5, 1, 2.5));
        z.setNoAi(true);
        z.setYRot(30); z.setXRot(80);
        Vec3 b = StandMath.behind(z, 1.5);
        double dist = Math.sqrt(Math.pow(b.x - z.getX(), 2) + Math.pow(b.z - z.getZ(), 2));
        Vec3 view = z.getViewVector(1f);
        double old = Math.sqrt(Math.pow(view.x * 1.5, 2) + Math.pow(view.z * 1.5, 2));
        report("f08", String.format("Abstand bei 80 Grad Neigung: neu %.2f, alt (behindTP) %.2f Bloecke", dist, old));
        check(helper, Math.abs(dist - 1.5) < 1e-6, "Abstand " + dist);
        helper.succeed();
    }

    // Fehler 18 bis 20: Stand-Entity spawnt, blockiert kein Bett und räumt sich ohne Besitzer selbst weg.
    @GameTest(template = "empty")
    public static void f20_stand_entity(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        level.setDayTime(18000);
        BlockPos head = new BlockPos(2, 1, 2);
        helper.setBlock(head, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.HEAD));
        helper.setBlock(head.south(), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.FOOT));

        FakePlayer p = player(helper, "requiem_stand");
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 1, 3.5));
        p.setPos(at.x, at.y, at.z);
        level.addNewPlayer(p); // damit StandEntity.tick seinen Besitzer findet
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(StandType.THE_WORLD.ordinal()); s.activateStand();
        StandManager.ensureStandEntity(p, s);
        StandEntity entity = s.getStandEntity();
        check(helper, entity != null && entity.isAlive(), "kein Stand-Entity");

        helper.runAfterDelay(2, () ->
        {
            report("f20", "Stand-Entity nach 2 Ticks: lebt=" + entity.isAlive() + ", Abstand zum Besitzer " + String.format("%.2f", entity.distanceTo(p)) + " Bloecke");
            check(helper, entity.isAlive(), "Stand-Entity verschwunden, obwohl der Besitzer da ist");
            var result = p.startSleepInBed(helper.absolutePos(head));
            report("f19", "Schlafen mit Stand-Entity daneben: " + result.left().map(Object::toString).orElse("geschlafen"));
            check(helper, result.right().isPresent(), "Stand-Entity blockiert das Bett: " + result);
            p.stopSleeping();
            level.removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); // Besitzer geht
        });

        helper.runAfterDelay(5, () ->
        {
            report("f20", "Stand nach dem Verschwinden des Besitzers entfernt: " + entity.isRemoved());
            check(helper, entity.isRemoved(), "verwaister Stand bleibt");
            StandManager.ensureStandEntity(p, s);
            report("f20", "ensureStandEntity spawnt neu: " + (s.getStandEntity() != null && s.getStandEntity() != entity));
            check(helper, s.getStandEntity() != null && s.getStandEntity() != entity, "kein neuer Stand");
            helper.succeed();
        });
    }

    static FakePlayer standUser(GameTestHelper helper, String name, StandType type, double x)
    {
        FakePlayer p = player(helper, name);
        Vec3 at = helper.absoluteVec(new Vec3(x, 1, 1.5));
        p.setPos(at.x, at.y, at.z);
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(type.ordinal()); s.activateStand();
        return p;
    }

    static double horizontal(net.minecraft.world.entity.Entity a, net.minecraft.world.entity.Entity b) { return Math.sqrt(Math.pow(a.getX() - b.getX(), 2) + Math.pow(a.getZ() - b.getZ(), 2)); }

    // Fehler 13 (gleicher Aufbau wie MasterTests): Stand-Entity eines anderen Spielers in 1 Block, Sheer Heart Attack in 2, Schwein in 4.
    @GameTest(template = "empty")
    public static void f13_hth_skips_stands(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        FakePlayer user = standUser(helper, "requiem_hth", StandType.HIGHWAY_TO_HELL, 1.5);
        FakePlayer other = standUser(helper, "requiem_kq", StandType.KILLER_QUEEN, 6.5);
        level.addNewPlayer(other);
        StandEntity standEntity = StandEntity.create(other, StandType.KILLER_QUEEN);
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 1, 1.5));
        standEntity.moveTo(at);
        level.addFreshEntity(standEntity);
        net.guerkhd.minecraftrequiem.entity.SheerHeartAttack sha = net.guerkhd.minecraftrequiem.entity.SheerHeartAttack.create(level, helper.absoluteVec(new Vec3(3.5, 1, 1.5)), 0f);
        level.addFreshEntity(sha);
        net.minecraft.world.entity.animal.Pig pig = helper.spawn(EntityType.PIG, new Vec3(5.5, 1, 1.5));
        pig.setNoAi(true);
        float pig0 = pig.getHealth(), sha0 = sha.getHealth();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingHurtEvent(user, net.minecraft.world.damagesource.DamageSource.GENERIC, 4f));
        report("f13", String.format("4 Schaden am Nutzer gespiegelt: Sheer Heart Attack %.0f -> %.0f, Schwein %.0f -> %.0f", sha0, sha.getHealth(), pig0, pig.getHealth()));
        level.removePlayerImmediately(other, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        check(helper, pig.getHealth() < pig0, "der Schaden ist an einem unverwundbaren Stand oder Sheer Heart Attack verpufft");
        helper.succeed();
    }

    // Fehler 18 (gleicher Aufbau wie MasterTests): Das Stand-Entity nach 3605 Ticks.
    @GameTest(template = "empty", timeoutTicks = 3700)
    public static void f18_stand_lasts(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        FakePlayer owner = standUser(helper, "requiem_owner18", StandType.THE_WORLD, 1.5);
        level.addNewPlayer(owner);
        PlayerStand s = stand(owner);
        StandManager.ensureStandEntity(owner, s);
        StandEntity entity = s.getStandEntity();
        helper.runAtTickTime(3605, () ->
        {
            report("f18", "nach 3605 Ticks: lebt=" + entity.isAlive() + String.format(", Abstand zum Besitzer %.2f", horizontal(entity, owner)));
            level.removePlayerImmediately(owner, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            check(helper, entity.isAlive() && Math.abs(horizontal(entity, owner) - 1.5) < 0.1, "Stand nach 3 Minuten weg oder nicht mehr hinter dem Besitzer");
            helper.succeed();
        });
    }

    // Fehler 21 (gleicher Aufbau wie MasterTests): Besitzer schaut 80 Grad nach unten.
    @GameTest(template = "empty")
    public static void f21_stand_behind_looking_down(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        FakePlayer owner = standUser(helper, "requiem_owner21", StandType.THE_WORLD, 2.5);
        owner.setYRot(135); owner.setYHeadRot(135); owner.setXRot(80);
        level.addNewPlayer(owner);
        PlayerStand s = stand(owner);
        StandManager.ensureStandEntity(owner, s);
        StandEntity entity = s.getStandEntity();
        helper.runAtTickTime(20, () ->
        {
            double fx = -Math.sin(Math.toRadians(135)), fz = Math.cos(Math.toRadians(135));
            double fwd = (entity.getX() - owner.getX()) * fx + (entity.getZ() - owner.getZ()) * fz;
            report("f21", String.format("Stand-Entity, Yaw 135, Blick 80 Grad nach unten, nach 20 Ticks: %.2f Bloecke %s dem Spieler", Math.abs(fwd), fwd > 0 ? "VOR" : "hinter"));
            level.removePlayerImmediately(owner, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            check(helper, fwd < -1.2, String.format("Stand steht vor oder im Spieler (%.2f)", fwd));
            helper.succeed();
        });
    }

    // Highway to Hell: V ist ein echter, voll aufgeladener Schlag auf den Nutzer, der als gewoehnlicher Schaden ankommt.
    @GameTest(template = "empty")
    public static void f22_hth_hits_user(GameTestHelper helper)
    {
        float[] taken = {0};
        boolean[] generic = {false};
        FakePlayer p = new FakePlayer(helper.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "requiem_hth22"))
        {
            { attackStrengthTicker = 100; } // voll aufgeladen

            @Override
            public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount)
            {
                taken[0] += amount;
                generic[0] = source == net.minecraft.world.damagesource.DamageSource.GENERIC;
                return true;
            }
        };
        ItemStack sword = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);
        // Eine FakePlayer tickt nicht, also uebernimmt sie die Werte des Schwerts nicht von selbst.
        p.getAttributes().addTransientAttributeModifiers(sword.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        StandEntity.hitUser(p);
        report("f22", "Diamantschwert auf den Nutzer: " + taken[0] + " Schaden (erwartet 7), gewoehnlicher Schaden: " + generic[0]
                + ", Schwert abgenutzt: " + (sword.getDamageValue() > 0));
        check(helper, taken[0] == 7f && generic[0] && sword.getDamageValue() > 0, "falscher Schlag");
        helper.succeed();
    }
}
