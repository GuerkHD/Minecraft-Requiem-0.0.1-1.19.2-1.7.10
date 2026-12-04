package net.guerkhd.minecraftrequiem.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** SERVER-Config: liegt pro Welt in serverconfig/ und wird beim Verbinden an den Client geschickt. */
public class MinecraftRequiemServerConfig
{
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue THE_WORLD_COST, D4C_COST, MAGICIANS_RED_COST, C_MOON_COST, WEATHER_REPORT_COST,
            ECHOS_ACT_3_COST, KILLER_QUEEN_COST, KING_CRIMSON_COST, GREEN_DAY_COST, ABILITY_COOLDOWN;

    static
    {
        BUILDER.push("Stand ability costs");
        THE_WORLD_COST = BUILDER.comment("How much food the The World teleport costs.").defineInRange("The World cost", 6, 0, 20);
        D4C_COST = BUILDER.defineInRange("D4C cost", 17, 0, 20);
        MAGICIANS_RED_COST = BUILDER.defineInRange("Fireball cost", 5, 0, 20);
        C_MOON_COST = BUILDER.defineInRange("C-Moon cost", 7, 0, 20);
        WEATHER_REPORT_COST = BUILDER.defineInRange("Weather Report cost", 6, 0, 20);
        ECHOS_ACT_3_COST = BUILDER.defineInRange("Act 3 cost", 12, 0, 20);
        KILLER_QUEEN_COST = BUILDER.defineInRange("Bomb cost", 7, 0, 20);
        KING_CRIMSON_COST = BUILDER.defineInRange("Epitaph cost", 9, 0, 20);
        GREEN_DAY_COST = BUILDER.defineInRange("Green Day cost", 12, 0, 20);
        ABILITY_COOLDOWN = BUILDER.comment("Ticks before the ability key works again. 20 ticks = 1 second.").defineInRange("Ability cooldown", 20, 0, 1200);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
