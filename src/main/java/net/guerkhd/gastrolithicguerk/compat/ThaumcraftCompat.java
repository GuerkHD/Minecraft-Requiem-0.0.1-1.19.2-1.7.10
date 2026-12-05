package net.guerkhd.gastrolithicguerk.compat;

import net.guerkhd.gastrolithicguerk.block.ModBlocks;
import net.guerkhd.gastrolithicguerk.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.lang.reflect.Method;

/**
 * Thaumcraft 4: aspects for every item and block, so they can be scanned and smelted into essentia.
 * Thaumcraft adds the tool aspects (Telum, Perfodio, Instrumentum, Meto) and Tutamen for armor by itself.
 * At most 50 in total per item, or the Alchemical Furnace won't take it.
 */
class ThaumcraftCompat
{
    private static Class<?> aspectList;
    private static Method getAspect;
    private static Method add;
    private static Method register;

    static void init() throws Exception
    {
        Class<?> aspect = Class.forName("thaumcraft.api.aspects.Aspect");
        aspectList = Class.forName("thaumcraft.api.aspects.AspectList");
        getAspect = aspect.getMethod("getAspect", String.class);
        add = aspectList.getMethod("add", aspect, int.class);
        register = Class.forName("thaumcraft.api.ThaumcraftApi").getMethod("registerObjectTag", ItemStack.class, aspectList);

        tag(ModBlocks.GUERK_ORE, "terra", 1, "metallum", 3, "fames", 1);
        tag(ModItems.GUERK_DUST, "metallum", 3, "perditio", 1, "fames", 1);
        tag(ModItems.GUERK_INGOT, "metallum", 4, "fames", 2);
        tag(ModItems.GUERK_NUGGET, "metallum", 1);
        tag(ModBlocks.GUERK_BLOCK, "metallum", 27, "fames", 13);
        tag(ModItems.GUERK_SWORD, "metallum", 6, "fames", 3, "arbor", 1);
        tag(ModItems.GUERK_PICKAXE, "metallum", 9, "fames", 4, "arbor", 1);
        tag(ModItems.GUERK_AXE, "metallum", 9, "fames", 4, "arbor", 1);
        tag(ModItems.GUERK_SHOVEL, "metallum", 3, "fames", 1, "arbor", 1);
        tag(ModItems.GUERK_HOE, "metallum", 6, "fames", 3, "arbor", 1);
        tag(ModItems.GUERK_HELMET, "metallum", 15, "fames", 7);
        tag(ModItems.GUERK_CHESTPLATE, "metallum", 24, "fames", 12);
        tag(ModItems.GUERK_LEGGINGS, "metallum", 21, "fames", 10);
        tag(ModItems.GUERK_BOOTS, "metallum", 12, "fames", 6);
    }

    private static void tag(Block block, Object... aspects) throws Exception
    {
        tag(Item.getItemFromBlock(block), aspects);
    }

    /** aspects: tag name, amount, tag name, amount, ... */
    private static void tag(Item item, Object... aspects) throws Exception
    {
        Object list = aspectList.getConstructor().newInstance();
        for(int i = 0; i < aspects.length; i += 2)
        {
            Object aspect = getAspect.invoke(null, aspects[i]);
            if(aspect == null) throw new IllegalArgumentException("Unknown aspect " + aspects[i]);
            add.invoke(list, aspect, aspects[i + 1]);
        }
        // Any metadata, so damaged tools keep their aspects.
        register.invoke(null, new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), list);
    }
}
