package net.guerkhd.minecraftrequiem.compat.tconstruct;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

/** Nur laden, wenn ModList.get().isLoaded("tconstruct"). */
public class TinkersCompat
{
    // Registrierung, wie in TinkerModifiers
    private static final ModifierDeferredRegister MODIFIERS = ModifierDeferredRegister.create(MinecraftRequiem.MOD_ID);
    public static final StaticModifier<HungryModifier> HUNGRY = MODIFIERS.register("hungry", HungryModifier::new);

    public static void register(IEventBus modEventBus) { MODIFIERS.register(modEventBus); }
}
