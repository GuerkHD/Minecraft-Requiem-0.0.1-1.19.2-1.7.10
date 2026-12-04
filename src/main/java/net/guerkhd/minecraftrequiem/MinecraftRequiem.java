package net.guerkhd.minecraftrequiem;

import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.client.ConfigScreen;
import net.guerkhd.minecraftrequiem.compat.tconstruct.TinkersCompat;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemClientConfig;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.ModEntities;
import net.guerkhd.minecraftrequiem.fluid.ModFluids;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.sound.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MinecraftRequiem.MOD_ID)
public class MinecraftRequiem
{
    public static final String MOD_ID = "minecraftrequiem";

    public MinecraftRequiem()
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);

        // The ore vein is data: data/minecraftrequiem/worldgen and forge/biome_modifier.
        ModEffects.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        if(ModList.get().isLoaded("tconstruct")) TinkersCompat.register(modEventBus);
        ModSounds.register(modEventBus);

        modEventBus.addListener(this::commonSetup);

        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, MinecraftRequiemClientConfig.SPEC, "minecraftrequiem-client.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MinecraftRequiemCommonConfig.SPEC, "minecraftrequiem-common.toml");
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ConfigScreen::register);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        event.enqueueWork(ModMessages::register);
    }
}