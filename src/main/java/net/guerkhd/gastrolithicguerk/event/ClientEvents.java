package net.guerkhd.gastrolithicguerk.event;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.guerkhd.gastrolithicguerk.compat.TinkersCompat;
import net.guerkhd.gastrolithicguerk.config.GastrolithicGuerkConfig;
import net.guerkhd.gastrolithicguerk.item.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@SideOnly(Side.CLIENT)
public class ClientEvents
{
    /** FML event bus: the config screen. */
    public static class ClientFmlEvents
    {
        @SubscribeEvent
        public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event)
        {
            if(event.modID.equals(GastrolithicGuerk.MOD_ID)) GastrolithicGuerkConfig.sync();
        }
    }

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event)
    {
        // Block texture atlas: textures for the molten Guerk fluid (Tinkers' Construct).
        if(event.map.getTextureType() == 0) TinkersCompat.registerFluidIcons(event.map);
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event)
    {
        List<String> tooltips = event.toolTip;
        ItemStack stack = event.itemStack;

        if(!ModItems.hasFoodLeech(stack)) return;

        String line = foodLeechLine();

        // Put it right after the last attribute line (they are blue).
        int lastAttribute = -1;
        for(int i = 0; i < tooltips.size(); i++)
        {
            if(tooltips.get(i).startsWith(EnumChatFormatting.BLUE.toString())) lastAttribute = i;
        }

        if(lastAttribute >= 0)
        {
            tooltips.add(lastAttribute + 1, line);
        }
        else
        {
            // No attributes yet (the hoe): start the attribute block like vanilla, with an empty line.
            int index = Math.min(1, tooltips.size());
            tooltips.add(index, line);
            tooltips.add(index, "");
        }
    }

    /**
     * Same format as the vanilla attribute lines, e.g. "+5 Attack Damage".
     */
    private static String foodLeechLine()
    {
        return EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted("attribute.modifier.plus.0",
                String.valueOf(ModItems.GUERK_FOOD_LEECH), StatCollector.translateToLocal("attribute.name." + GastrolithicGuerk.MOD_ID + ".foodLeech"));
    }
}
