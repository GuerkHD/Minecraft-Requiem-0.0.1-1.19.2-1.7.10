package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.Locale;

/**
 * The stand IDs, shared by server and client (the packets used to have one copy of this enum each).
 * The ordinal is the stand ID that is saved and synced, so the order must not change.
 */
public enum StandType
{
    //               HUD name           color
    THE_WORLD(      "The World",       ChatFormatting.GOLD),
    D4C(            "D4C",             ChatFormatting.BLUE),
    MAGICIANS_RED(  "Magician's Red",  ChatFormatting.RED),
    C_MOON(         "C-Moon",          ChatFormatting.DARK_GREEN),
    WEATHER_REPORT( "Weather Report",  ChatFormatting.WHITE),
    ECHOES(         "Echoes Act 3",    ChatFormatting.GREEN),
    HIGHWAY_TO_HELL("Highway to Hell", ChatFormatting.DARK_PURPLE),
    KILLER_QUEEN(   "Killer Queen",    ChatFormatting.LIGHT_PURPLE),
    KING_CRIMSON(   "King Crimson",    ChatFormatting.DARK_RED),
    GREEN_DAY(      "Green Day",       ChatFormatting.DARK_GREEN),
    UNKNOWN(        "unknown",         ChatFormatting.GRAY);

    public static final int STAND_COUNT = 10;

    private final String hudName;
    private final ChatFormatting color;
    private final ResourceLocation skin;

    StandType(String hudName, ChatFormatting color)
    {
        this.hudName = hudName;
        this.color = color;
        this.skin = new ResourceLocation(MinecraftRequiem.MOD_ID, "textures/entity/stand/" + getEntityName() + ".png");
    }

    public static StandType byId(int id)
    {
        return id >= 0 && id < STAND_COUNT ? values()[id] : UNKNOWN;
    }

    public String getHudName()
    {
        return hudName;
    }

    public ChatFormatting getColor()
    {
        return color;
    }

    /**
     * The stand's skin, 64x64: the player skin layout, or for Highway to Hell its own (tools/stand_textures.py).
     */
    public ResourceLocation getSkin()
    {
        return skin;
    }

    /**
     * The food costs from the config, indexed by stand ID. The server sends its table to every client that joins
     * (StandSettingsS2CPacket), so the HUD shows the server's costs and not the client's own config.
     */
    public static int[] configCosts()
    {
        int[] costs = new int[STAND_COUNT];
        costs[THE_WORLD.ordinal()] = MinecraftRequiemCommonConfig.THE_WORLD_COST.get();
        costs[D4C.ordinal()] = MinecraftRequiemCommonConfig.D4C_COST.get();
        costs[MAGICIANS_RED.ordinal()] = MinecraftRequiemCommonConfig.MAGICIANS_RED_COST.get();
        costs[C_MOON.ordinal()] = MinecraftRequiemCommonConfig.C_MOON_COST.get();
        costs[WEATHER_REPORT.ordinal()] = MinecraftRequiemCommonConfig.WEATHER_REPORT_COST.get();
        costs[ECHOES.ordinal()] = MinecraftRequiemCommonConfig.ECHOES_ACT_3_COST.get();
        costs[HIGHWAY_TO_HELL.ordinal()] = 0; // costs health, not food (StandAbilities.highwayToHellDamage)
        costs[KILLER_QUEEN.ordinal()] = MinecraftRequiemCommonConfig.KILLER_QUEEN_COST.get();
        costs[KING_CRIMSON.ordinal()] = MinecraftRequiemCommonConfig.KING_CRIMSON_COST.get();
        costs[GREEN_DAY.ordinal()] = MinecraftRequiemCommonConfig.GREEN_DAY_COST.get();
        return costs;
    }

    /**
     * Food the ability key costs right now, 0 for none. D4C only crosses over outside the overworld;
     * in the overworld it teleports at The World's price (StandAbilities).
     */
    public int getCost(int[] costs, ResourceKey<Level> dimension)
    {
        if(this == UNKNOWN || costs == null || costs.length < STAND_COUNT) return 0;
        if(this == D4C && dimension == Level.OVERWORLD) return costs[THE_WORLD.ordinal()];
        return costs[ordinal()];
    }

    public boolean hasStandEntity()
    {
        return this != UNKNOWN;
    }

    /**
     * The entity type, as Sheer Heart Attack has its own: mods that name entities by type (health bars) show the stand's
     * name instead of one shared "Stand" (ModEntities.STANDS). Also the lang key: entity.minecraftrequiem.killer_queen
     */
    public String getEntityName()
    {
        return name().toLowerCase(Locale.ROOT);
    }

    /**
     * All stands but Highway to Hell have a player-shaped body (StandModel) and a face for the HUD.
     * Highway to Hell is four propellers on stalks (HighwayToHellModel) with its own HUD icon.
     */
    public boolean isHumanoid()
    {
        return this != HIGHWAY_TO_HELL && this != UNKNOWN;
    }
}
