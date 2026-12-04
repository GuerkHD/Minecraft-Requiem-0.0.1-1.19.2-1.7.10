package net.guerkhd.minecraftrequiem.config;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.util.ModExplosion;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;

public class MinecraftRequiemCommonConfig
{
    private static final String COSTS = "stand_ability_costs";
    private static final String KILLER_QUEEN = "killer_queen_bombs";
    private static final String ORE = "guerk_ore_spawn";
    private static final String POTIONS = "potion_ids";
    private static final String COMPAT = "mod_compatibility";
    private static final String STANDS = "stands";

    /** In the order the config screen shows them. */
    public static final String[] CATEGORIES = {COSTS, KILLER_QUEEN, STANDS, ORE, COMPAT, POTIONS};

    private static final String[] BLOCK_INTERACTIONS = {"NONE", "BREAK", "DESTROY"};

    public static int THE_WORLD_COST = 6;
    public static int D4C_COST = 17;
    public static int MAGICIANS_RED_COST = 5;
    public static int C_MOON_COST = 7;
    public static int WEATHER_REPORT_COST = 6;
    public static int ECHOES_ACT_3_COST = 12;
    public static int KILLER_QUEEN_COST = 7;
    public static int KING_CRIMSON_COST = 9;
    public static int GREEN_DAY_COST = 12;

    public static int ABILITY_COOLDOWN = 20;

    public static ModExplosion.BlockInteraction BOMB_DESTRUCTION = ModExplosion.BlockInteraction.NONE;
    public static ModExplosion.BlockInteraction HEART_ATTACK_DESTRUCTION = ModExplosion.BlockInteraction.BREAK;

    public static int GUERK_ORE_VEINS_PER_CHUNK = 5;
    public static int GUERK_ORE_VEIN_SIZE = 5;

    // Minecraft 1.7.10 has no potion registry, only a fixed ID array. Every mod has to pick its own IDs.
    public static int TIME_STOP_ID = 70;
    public static int BOMB_ID = 71;
    public static int GREEN_DAY_ID = 72;
    public static int THREE_FREEZE_ID = 73;
    public static int EPITAPH_ID = 74;
    public static int CONSTIPATION_ID = 75;
    public static int LEVITATION_ID = 76;

    public static int TINKERS_MATERIAL_ID = 218;

    public static boolean ONLY_STAND_USERS_SEE_STANDS = true;
    public static float STAND_OPACITY = 0.5f;

    public static Configuration config;

    /** Set on every (re)load; the server then sends the new settings to everyone on its next tick (ModTickEvents). */
    public static volatile boolean settingsChanged;

    public static void load(File file)
    {
        config = new Configuration(file);
        config.load();
        sync();
    }

    /**
     * Reads all values. Also called when the config screen changed something.
     */
    public static void sync()
    {
        config.setCategoryComment(COSTS, "Stand ability costs and cooldown");
        ABILITY_COOLDOWN = config.getInt("abilityCooldown", COSTS, 20, 0, 1200, "Ticks before the ability key works again. 20 ticks = 1 second.");
        THE_WORLD_COST = config.getInt("theWorldCost", COSTS, 6, 0, 20, "How much food The World's teleport costs.");
        D4C_COST = config.getInt("d4cCost", COSTS, 17, 0, 20, "How much food D4C's dimension jump costs.");
        MAGICIANS_RED_COST = config.getInt("fireballCost", COSTS, 5, 0, 20, "How much food Magician's Red's fireball costs.");
        C_MOON_COST = config.getInt("cMoonCost", COSTS, 7, 0, 20, "How much food C-Moon's gravity reversal costs.");
        WEATHER_REPORT_COST = config.getInt("weatherReportCost", COSTS, 6, 0, 20, "How much food Weather Report's weather control costs.");
        ECHOES_ACT_3_COST = config.getInt("act3Cost", COSTS, 12, 0, 20, "How much food each hit with Echoes Act 3 costs.");
        KILLER_QUEEN_COST = config.getInt("bombCost", COSTS, 7, 0, 20, "How much food detonating Killer Queen's bombs costs.");
        KING_CRIMSON_COST = config.getInt("epitaphCost", COSTS, 9, 0, 20, "How much food King Crimson's Epitaph costs.");
        GREEN_DAY_COST = config.getInt("greenDayCost", COSTS, 12, 0, 20, "How much food Green Day's mold costs.");

        config.setCategoryComment(KILLER_QUEEN, "Block damage from Killer Queen's explosions");
        BOMB_DESTRUCTION = blockInteraction(config.getString("firstBombBlockDamage", KILLER_QUEEN, "NONE",
                "Block damage of Killer Queen's bombs: NONE, BREAK or DESTROY.",
                BLOCK_INTERACTIONS), ModExplosion.BlockInteraction.NONE);
        HEART_ATTACK_DESTRUCTION = blockInteraction(config.getString("secondBombBlockDamage", KILLER_QUEEN, "BREAK",
                "Block damage of Sheer Heart Attack: NONE, BREAK or DESTROY.",
                BLOCK_INTERACTIONS), ModExplosion.BlockInteraction.BREAK);

        config.setCategoryComment(ORE, "Guerk Ore spawn");
        GUERK_ORE_VEINS_PER_CHUNK = config.getInt("veinsPerChunk", ORE, 5, 1, 15, "How many Guerk Ore veins spawn per chunk.");
        GUERK_ORE_VEIN_SIZE = config.getInt("veinSize", ORE, 5, 1, 15, "How many Guerk Ore blocks spawn per vein.");

        config.setCategoryComment(POTIONS, "Potion IDs, below 128. Must match on client and server.");
        TIME_STOP_ID = config.getInt("timeStop", POTIONS, 70, 24, 127, "");
        BOMB_ID = config.getInt("bomb", POTIONS, 71, 24, 127, "");
        GREEN_DAY_ID = config.getInt("greenDay", POTIONS, 72, 24, 127, "");
        THREE_FREEZE_ID = config.getInt("threeFreeze", POTIONS, 73, 24, 127, "");
        EPITAPH_ID = config.getInt("epitaph", POTIONS, 74, 24, 127, "");
        CONSTIPATION_ID = config.getInt("constipation", POTIONS, 75, 24, 127, "");
        LEVITATION_ID = config.getInt("levitation", POTIONS, 76, 24, 127, "");

        config.setCategoryComment(STANDS, "How stands are shown");
        ONLY_STAND_USERS_SEE_STANDS = config.getBoolean("onlyStandUsersSeeStands", STANDS, true,
                "Only stand users can see stands. Set by the server.");
        STAND_OPACITY = (float) config.get(STANDS, "standOpacity", 0.5,
                "How solid stands are drawn. 1.0 = solid.", 0.1, 1.0).getDouble(0.5);

        config.setCategoryComment(COMPAT, "Settings for other mods");
        TINKERS_MATERIAL_ID = config.getInt("tinkersMaterialId", COMPAT, 218, 0, 32767,
                "Tinkers' Construct material ID for Guerk. Must be unique.");

        // Screen order: the cooldown, then the stands by ID.
        config.setCategoryPropertyOrder(COSTS, new ArrayList<String>(Arrays.asList("abilityCooldown", "theWorldCost", "d4cCost",
                "fireballCost", "cMoonCost", "weatherReportCost", "act3Cost", "bombCost", "epitaphCost", "greenDayCost")));
        config.setCategoryRequiresMcRestart(POTIONS, true);
        config.setCategoryRequiresMcRestart(COMPAT, true);
        for(String category : CATEGORIES)
        {
            config.setCategoryLanguageKey(category, "config." + MinecraftRequiem.MOD_ID + "." + category);
            for(Property property : config.getCategory(category).getOrderedValues())
            {
                property.setLanguageKey("config." + MinecraftRequiem.MOD_ID + "." + property.getName());
            }
        }

        if(config.hasChanged()) config.save();
        settingsChanged = true;
    }

    private static ModExplosion.BlockInteraction blockInteraction(String value, ModExplosion.BlockInteraction fallback)
    {
        try
        {
            return ModExplosion.BlockInteraction.valueOf(value.trim().toUpperCase());
        }
        catch(IllegalArgumentException e)
        {
            return fallback;
        }
    }
}
