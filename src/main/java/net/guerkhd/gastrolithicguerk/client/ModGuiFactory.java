package net.guerkhd.gastrolithicguerk.client;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.guerkhd.gastrolithicguerk.config.GastrolithicGuerkConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The "Config" button in the mod list. Forge builds the screen from the config file's categories.
 * Changes are applied by ClientEvents.ClientFmlEvents.onConfigChanged.
 */
public class ModGuiFactory implements IModGuiFactory
{
    @Override
    public void initialize(Minecraft minecraftInstance) {    }

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass()
    {
        return ConfigScreen.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories()
    {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element)
    {
        return null;
    }

    public static class ConfigScreen extends GuiConfig
    {
        public ConfigScreen(GuiScreen parent)
        {
            super(parent, elements(), GastrolithicGuerk.MOD_ID, false, false, GastrolithicGuerk.MOD_NAME);
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private static List<IConfigElement> elements()
        {
            List<IConfigElement> elements = new ArrayList<IConfigElement>();
            for(String category : GastrolithicGuerkConfig.CATEGORIES)
            {
                elements.add(new ConfigElement(GastrolithicGuerkConfig.config.getCategory(category)));
            }
            return elements;
        }
    }
}
