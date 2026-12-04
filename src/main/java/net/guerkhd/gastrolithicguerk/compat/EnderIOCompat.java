package net.guerkhd.gastrolithicguerk.compat;

import cpw.mods.fml.common.event.FMLInterModComms;
import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;

/**
 * Ender IO: SAG Mill recipes, sent as the same XML format Ender IO uses for its own recipe files.
 * Same numbers as Ender IO's recipes for copper or tin.
 */
class EnderIOCompat
{
    private static final String GUERK_DUST = "modID=\"" + GastrolithicGuerk.MOD_ID + "\" itemName=\"guerk_dust\"";

    static void init()
    {
        String xml = "<SAGMillRecipes>"
                + "<recipeGroup name=\"" + GastrolithicGuerk.MOD_NAME + "\">"
                + "<recipe name=\"GuerkOre\" energyCost=\"3600\">"
                + "<input><itemStack oreDictionary=\"oreGuerk\" /></input>"
                + "<output>"
                + "<itemStack " + GUERK_DUST + " number=\"2\" />"
                + "<itemStack modID=\"minecraft\" itemName=\"cobblestone\" chance=\"0.15\" />"
                + "</output>"
                + "</recipe>"
                + "<recipe name=\"GuerkIngot\" energyCost=\"2400\">"
                + "<input><itemStack oreDictionary=\"ingotGuerk\" /></input>"
                + "<output><itemStack " + GUERK_DUST + " /></output>"
                + "</recipe>"
                + "</recipeGroup>"
                + "</SAGMillRecipes>";

        FMLInterModComms.sendMessage(ModCompat.ENDER_IO, "recipe:sagmill", xml);
    }
}
