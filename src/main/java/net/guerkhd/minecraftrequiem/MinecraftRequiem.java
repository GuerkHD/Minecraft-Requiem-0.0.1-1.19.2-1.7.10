package net.guerkhd.minecraftrequiem;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.command.StandCommand;
import net.guerkhd.minecraftrequiem.compat.ThaumcraftCompat;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.ModEntities;
import net.guerkhd.minecraftrequiem.event.ModEvents;
import net.guerkhd.minecraftrequiem.event.ModTickEvents;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.item.ModRecipes;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.proxy.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

@Mod(modid = MinecraftRequiem.MOD_ID, name = MinecraftRequiem.MOD_NAME, version = MinecraftRequiem.VERSION,
        guiFactory = "net.guerkhd.minecraftrequiem.client.ModGuiFactory")
public class MinecraftRequiem
{
    public static final String MOD_ID = "minecraftrequiem";
    public static final String MOD_NAME = "Minecraft Requiem";
    public static final String VERSION = "1.0.1-1.7.10";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static MinecraftRequiem instance;

    @SidedProxy(clientSide = "net.guerkhd.minecraftrequiem.proxy.ClientProxy",
                serverSide = "net.guerkhd.minecraftrequiem.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        MinecraftRequiemCommonConfig.load(new File(event.getModConfigurationDirectory(), "minecraftrequiem-common.cfg"));

        ModEffects.register();
        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        ModMessages.register();

        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event)
    {
        ModRecipes.register();

        if(Loader.isModLoaded("Thaumcraft"))
        {
            try
            {
                ThaumcraftCompat.init();
                LOGGER.info("Loaded Thaumcraft integration.");
            }
            catch(Throwable t)
            {
                LOGGER.error("Could not load the Thaumcraft integration.", t);
            }
        }

        MinecraftForge.EVENT_BUS.register(new ModEvents());
        FMLCommonHandler.instance().bus().register(new ModTickEvents());

        proxy.init(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event)
    {
        event.registerServerCommand(new StandCommand());
    }
}
