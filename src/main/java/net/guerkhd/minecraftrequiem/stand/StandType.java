package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.config.MinecraftRequiemServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum StandType
{
    //              HUD-Name           Farbe                       sichtbares Entity
    THE_WORLD(      "The World",       ChatFormatting.GOLD,        true),
    D4C(            "D4C",             ChatFormatting.BLUE,        true),
    MAGICIANS_RED(  "Magician's Red",  ChatFormatting.RED,         true),
    C_MOON(         "C-Moon",          ChatFormatting.DARK_GREEN,  true),
    WEATHER_REPORT( "Weather Report",  ChatFormatting.WHITE,       true),
    ECHOS(          "Echoes Act 3",    ChatFormatting.GREEN,       true),
    HIGHWAY_TO_HELL("Highway to Hell", ChatFormatting.DARK_PURPLE, false),
    KILLER_QUEEN(   "Killer Queen",    ChatFormatting.LIGHT_PURPLE,true),
    KING_CRIMSON(   "King Crimson",    ChatFormatting.DARK_RED,    true),
    GREEN_DAY(      "Green Day",       ChatFormatting.DARK_GREEN,  true),
    UNKNOWN(        "unknown",         ChatFormatting.GRAY,        false);

    public static final int STAND_COUNT = 10;

    private final String hudName;
    private final ChatFormatting color;
    private final boolean hasStandEntity;

    StandType(String hudName, ChatFormatting color, boolean hasStandEntity)
    {
        this.hudName = hudName;
        this.color = color;
        this.hasStandEntity = hasStandEntity;
    }

    public static StandType byId(int id) { return id >= 0 && id < STAND_COUNT ? values()[id] : UNKNOWN; }
    public boolean hasStandEntity() { return hasStandEntity; }

    /** Name im HUD, in der Farbe des Stands. */
    public Component getDisplayName()
    {
        return Component.literal(hudName).withStyle(color);
    }

    /** Chat-Zeile beim Erwachen; nur D4C heißt dort anders. */
    public Component getAwakeningName()
    {
        return this == D4C ? Component.literal("Dirty Deeds Done Dirt Cheap").withStyle(color) : getDisplayName();
    }

    /** Hungerkosten der Fähigkeit aus der SERVER-Config (Abschnitt 11.1); 0 = keine Fähigkeit. */
    public int getCost()
    {
        return switch(this)
        {
            case THE_WORLD -> MinecraftRequiemServerConfig.THE_WORLD_COST.get();
            case D4C -> MinecraftRequiemServerConfig.D4C_COST.get();
            case MAGICIANS_RED -> MinecraftRequiemServerConfig.MAGICIANS_RED_COST.get();
            case C_MOON -> MinecraftRequiemServerConfig.C_MOON_COST.get();
            case WEATHER_REPORT -> MinecraftRequiemServerConfig.WEATHER_REPORT_COST.get();
            case ECHOS -> MinecraftRequiemServerConfig.ECHOS_ACT_3_COST.get();
            case KILLER_QUEEN -> MinecraftRequiemServerConfig.KILLER_QUEEN_COST.get();
            case KING_CRIMSON -> MinecraftRequiemServerConfig.KING_CRIMSON_COST.get();
            case GREEN_DAY -> MinecraftRequiemServerConfig.GREEN_DAY_COST.get();
            default -> 0;
        };
    }
}
