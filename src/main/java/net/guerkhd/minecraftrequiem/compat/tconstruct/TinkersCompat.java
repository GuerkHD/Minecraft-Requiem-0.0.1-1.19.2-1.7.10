package net.guerkhd.minecraftrequiem.compat.tconstruct;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

/** Only load when ModList.get().isLoaded("tconstruct"). */
public class TinkersCompat
{
    // Registered like in TinkerModifiers
    private static final ModifierDeferredRegister MODIFIERS = ModifierDeferredRegister.create(MinecraftRequiem.MOD_ID);
    public static final StaticModifier<HungryModifier> HUNGRY = MODIFIERS.register("hungry", HungryModifier::new);

    public static void register(IEventBus modEventBus) { MODIFIERS.register(modEventBus); }
}
