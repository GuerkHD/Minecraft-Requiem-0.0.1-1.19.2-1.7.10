package net.guerkhd.gastrolithicguerk.config;

import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;

public class GastrolithicGuerkConfig
{
    private static final String ORE = "guerk_ore_spawn";
    private static final String POTIONS = "potion_ids";
    private static final String COMPAT = "mod_compatibility";

    /** In the order the config screen shows them. */
    public static final String[] CATEGORIES = {ORE, COMPAT, POTIONS};

    public static int GUERK_ORE_VEINS_PER_CHUNK = 5;
    public static int GUERK_ORE_VEIN_SIZE = 5;

    // Minecraft 1.7.10 has no potion registry, only a fixed ID array. Every mod has to pick its own IDs.
    public static int CONSTIPATION_ID = 75;

    public static int TINKERS_MATERIAL_ID = 218;

    public static Configuration config;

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
        config.setCategoryComment(ORE, "Guerk Ore spawn");
        GUERK_ORE_VEINS_PER_CHUNK = config.getInt("veinsPerChunk", ORE, 5, 1, 15, "How many Guerk Ore veins spawn per chunk.");
        GUERK_ORE_VEIN_SIZE = config.getInt("veinSize", ORE, 5, 1, 15, "How many Guerk Ore blocks spawn per vein.");

        config.setCategoryComment(POTIONS, "Potion IDs, below 128. Must match on client and server.");
        CONSTIPATION_ID = config.getInt("constipation", POTIONS, 75, 24, 127, "");

        config.setCategoryComment(COMPAT, "Settings for other mods");
        TINKERS_MATERIAL_ID = config.getInt("tinkersMaterialId", COMPAT, 218, 0, 32767,
                "Tinkers' Construct material ID for Guerk. Must be unique.");

        config.setCategoryRequiresMcRestart(POTIONS, true);
        config.setCategoryRequiresMcRestart(COMPAT, true);
        for(String category : CATEGORIES)
        {
            config.setCategoryLanguageKey(category, "config." + GastrolithicGuerk.MOD_ID + "." + category);
            for(Property property : config.getCategory(category).getOrderedValues())
            {
                property.setLanguageKey("config." + GastrolithicGuerk.MOD_ID + "." + property.getName());
            }
        }

        if(config.hasChanged()) config.save();
    }
}
