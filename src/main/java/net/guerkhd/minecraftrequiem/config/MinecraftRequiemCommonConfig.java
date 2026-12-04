package net.guerkhd.minecraftrequiem.config;

import net.minecraft.world.level.Explosion;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * config/minecraftrequiem-common.toml. Loaded on both sides; on a server only the server's file counts, and the values
 * the client needs are sent to it on join (StandSettingsS2CPacket). Lang keys: config.minecraftrequiem.&lt;name&gt;.
 */
public class MinecraftRequiemCommonConfig
{
    public static final String COSTS = "stand_ability_costs";
    public static final String KILLER_QUEEN = "killer_queen_bombs";
    public static final String STANDS = "stands";

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue ABILITY_COOLDOWN;
    public static final ForgeConfigSpec.IntValue THE_WORLD_COST;
    public static final ForgeConfigSpec.IntValue D4C_COST;
    public static final ForgeConfigSpec.IntValue MAGICIANS_RED_COST;
    public static final ForgeConfigSpec.IntValue C_MOON_COST;
    public static final ForgeConfigSpec.IntValue WEATHER_REPORT_COST;
    public static final ForgeConfigSpec.IntValue ECHOES_ACT_3_COST;
    public static final ForgeConfigSpec.IntValue KILLER_QUEEN_COST;
    public static final ForgeConfigSpec.IntValue KING_CRIMSON_COST;
    public static final ForgeConfigSpec.IntValue GREEN_DAY_COST;

    public static final ForgeConfigSpec.EnumValue<Explosion.BlockInteraction> BOMB_DESTRUCTION;
    public static final ForgeConfigSpec.EnumValue<Explosion.BlockInteraction> HEART_ATTACK_DESTRUCTION;

    public static final ForgeConfigSpec.BooleanValue ONLY_STAND_USERS_SEE_STANDS;

    static
    {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Stand ability costs and cooldown").push(COSTS);
        ABILITY_COOLDOWN = builder.comment("Ticks before the ability key works again. 20 ticks = 1 second.")
                .defineInRange("abilityCooldown", 20, 0, 1200);
        THE_WORLD_COST = cost(builder, "theWorldCost", 6, "How much food The World's teleport costs.");
        D4C_COST = cost(builder, "d4cCost", 17, "How much food D4C's dimension jump costs.");
        MAGICIANS_RED_COST = cost(builder, "fireballCost", 5, "How much food Magician's Red's fireball costs.");
        C_MOON_COST = cost(builder, "cMoonCost", 7, "How much food C-Moon's gravity reversal costs.");
        WEATHER_REPORT_COST = cost(builder, "weatherReportCost", 6, "How much food Weather Report's weather control costs.");
        ECHOES_ACT_3_COST = cost(builder, "act3Cost", 12, "How much food each hit with Echoes Act 3 costs.");
        KILLER_QUEEN_COST = cost(builder, "bombCost", 7, "How much food detonating Killer Queen's bombs costs.");
        KING_CRIMSON_COST = cost(builder, "epitaphCost", 9, "How much food King Crimson's Epitaph costs.");
        GREEN_DAY_COST = cost(builder, "greenDayCost", 12, "How much food Green Day's mold costs.");
        builder.pop();

        builder.comment("Block damage from Killer Queen's explosions").push(KILLER_QUEEN);
        BOMB_DESTRUCTION = builder.comment("Block damage of Killer Queen's bombs: NONE, BREAK or DESTROY.")
                .defineEnum("firstBombBlockDamage", Explosion.BlockInteraction.NONE);
        HEART_ATTACK_DESTRUCTION = builder.comment("Block damage of Sheer Heart Attack: NONE, BREAK or DESTROY.")
                .defineEnum("secondBombBlockDamage", Explosion.BlockInteraction.BREAK);
        builder.pop();

        builder.comment("How stands are shown").push(STANDS);
        ONLY_STAND_USERS_SEE_STANDS = builder.comment("Only stand users can see stands. Set by the server.")
                .define("onlyStandUsersSeeStands", true);
        builder.pop();

        SPEC = builder.build();
    }

    private static ForgeConfigSpec.IntValue cost(ForgeConfigSpec.Builder builder, String name, int defaultCost, String comment)
    {
        return builder.comment(comment).defineInRange(name, defaultCost, 0, 20);
    }
}
