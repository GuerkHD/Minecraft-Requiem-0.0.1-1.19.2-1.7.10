package net.guerkhd.minecraftrequiem.fluid;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

//SNIPPET:31
public class ModFluids
{
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MinecraftRequiem.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, MinecraftRequiem.MOD_ID);

    public static final RegistryObject<FluidType> MOLTEN_GUERK_TYPE = FLUID_TYPES.register("molten_guerk",
            () -> new FluidType(FluidType.Properties.create().temperature(1000).lightLevel(12).density(3000).viscosity(6000))
            {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
                {
                    consumer.accept(new IClientFluidTypeExtensions()
                    {
                        @Override public ResourceLocation getStillTexture() { return new ResourceLocation(MinecraftRequiem.MOD_ID, "block/molten_guerk_still"); }
                        @Override public ResourceLocation getFlowingTexture() { return new ResourceLocation(MinecraftRequiem.MOD_ID, "block/molten_guerk_flow"); }
                    });
                }
            });

    public static final RegistryObject<FlowingFluid> MOLTEN_GUERK = FLUIDS.register("molten_guerk",
            () -> new ForgeFlowingFluid.Source(ModFluids.PROPERTIES));
    public static final RegistryObject<FlowingFluid> FLOWING_MOLTEN_GUERK = FLUIDS.register("flowing_molten_guerk",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.PROPERTIES));

    // Nach den RegistryObjects deklarieren; die Lambdas oben laufen erst bei der Registrierung.
    private static final ForgeFlowingFluid.Properties PROPERTIES =
            new ForgeFlowingFluid.Properties(MOLTEN_GUERK_TYPE, MOLTEN_GUERK, FLOWING_MOLTEN_GUERK);
}
