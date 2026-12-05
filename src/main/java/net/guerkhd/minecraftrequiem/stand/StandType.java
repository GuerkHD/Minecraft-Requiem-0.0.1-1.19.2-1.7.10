package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.entity.EntityStand;
import net.minecraft.util.EnumChatFormatting;

/**
 * The stand IDs, shared by server and client (the 1.19 version had one copy of this enum per packet).
 * The ordinal is the stand ID that is saved and synced, so the order must not change.
 */
public enum StandType
{
    //                 HUD name           color                            entity
    THE_WORLD(        "The World",       EnumChatFormatting.GOLD,         EntityStand.TheWorld.class),
    D4C(              "D4C",             EnumChatFormatting.BLUE,         EntityStand.D4C.class),
    MAGICIANS_RED(    "Magician's Red",  EnumChatFormatting.RED,          EntityStand.MagiciansRed.class),
    C_MOON(           "C-Moon",          EnumChatFormatting.DARK_GREEN,   EntityStand.CMoon.class),
    WEATHER_REPORT(   "Weather Report",  EnumChatFormatting.WHITE,        EntityStand.WeatherReport.class),
    ECHOES(           "Echoes Act 3",    EnumChatFormatting.GREEN,        EntityStand.Echoes.class),
    HIGHWAY_TO_HELL(  "Highway to Hell", EnumChatFormatting.DARK_PURPLE,  EntityStand.HighwayToHell.class),
    KILLER_QUEEN(     "Killer Queen",    EnumChatFormatting.LIGHT_PURPLE, EntityStand.KillerQueen.class),
    KING_CRIMSON(     "King Crimson",    EnumChatFormatting.DARK_RED,     EntityStand.KingCrimson.class),
    GREEN_DAY(        "Green Day",       EnumChatFormatting.DARK_GREEN,   EntityStand.GreenDay.class),
    UNKNOWN(          "unknown",         EnumChatFormatting.GRAY,         null);

    public static final int STAND_COUNT = 10;

    private final String hudName;
    private final EnumChatFormatting color;
    private final Class<? extends EntityStand> entityClass;

    StandType(String hudName, EnumChatFormatting color, Class<? extends EntityStand> entityClass)
    {
        this.hudName = hudName;
        this.color = color;
        this.entityClass = entityClass;
    }

    public static StandType byId(int id)
    {
        return id >= 0 && id < STAND_COUNT ? values()[id] : UNKNOWN;
    }

    public String getHudName()
    {
        return hudName;
    }

    public EnumChatFormatting getColor()
    {
        return color;
    }

    /**
     * The stand's skin, 64x64: the player skin layout, or for Highway to Hell its own (tools/stand_textures.py).
     */
    public String getSkinPath()
    {
        return "textures/entity/stand/" + getEntityName() + ".png";
    }

    /**
     * The food costs from the config, indexed by stand ID. The server sends its table to every client that joins
     * (StandSettingsS2CPacket), so the HUD shows the server's costs and not the client's own config.
     */
    public static int[] configCosts()
    {
        int[] costs = new int[STAND_COUNT];
        costs[THE_WORLD.ordinal()] = MinecraftRequiemCommonConfig.THE_WORLD_COST;
        costs[D4C.ordinal()] = MinecraftRequiemCommonConfig.D4C_COST;
        costs[MAGICIANS_RED.ordinal()] = MinecraftRequiemCommonConfig.MAGICIANS_RED_COST;
        costs[C_MOON.ordinal()] = MinecraftRequiemCommonConfig.C_MOON_COST;
        costs[WEATHER_REPORT.ordinal()] = MinecraftRequiemCommonConfig.WEATHER_REPORT_COST;
        costs[ECHOES.ordinal()] = MinecraftRequiemCommonConfig.ECHOES_ACT_3_COST;
        costs[HIGHWAY_TO_HELL.ordinal()] = 0; // costs health, not food (StandAbilities.highwayToHellDamage)
        costs[KILLER_QUEEN.ordinal()] = MinecraftRequiemCommonConfig.KILLER_QUEEN_COST;
        costs[KING_CRIMSON.ordinal()] = MinecraftRequiemCommonConfig.KING_CRIMSON_COST;
        costs[GREEN_DAY.ordinal()] = MinecraftRequiemCommonConfig.GREEN_DAY_COST;
        return costs;
    }

    /**
     * Food the ability key costs right now, 0 for none. D4C only crosses over outside the overworld;
     * in the overworld it teleports at The World's price (StandAbilities).
     */
    public int getCost(int[] costs, int dimension)
    {
        if(this == UNKNOWN || costs == null || costs.length < STAND_COUNT) return 0;
        if(this == D4C && dimension == 0) return costs[THE_WORLD.ordinal()];
        return costs[ordinal()];
    }

    public boolean hasStandEntity()
    {
        return entityClass != null;
    }

    public Class<? extends EntityStand> getEntityClass()
    {
        return entityClass;
    }

    /**
     * The entity type, as Sheer Heart Attack has its own: mods that name entities by type (health bars) show the stand's
     * name instead of one shared "Stand". Also the lang key: entity.minecraftrequiem.killer_queen.name
     */
    public String getEntityName()
    {
        return name().toLowerCase();
    }

    /**
     * All stands but Highway to Hell have a player-shaped body (ModelStand) and a face for the HUD.
     * Highway to Hell is four propellers on stalks (ModelHighwayToHell) with its own HUD icon.
     */
    public boolean isHumanoid()
    {
        return this != HIGHWAY_TO_HELL && this != UNKNOWN;
    }
}
