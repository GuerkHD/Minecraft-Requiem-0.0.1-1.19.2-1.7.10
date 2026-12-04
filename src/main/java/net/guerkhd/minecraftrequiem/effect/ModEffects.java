package net.guerkhd.minecraftrequiem.effect;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects
{
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MinecraftRequiem.MOD_ID);

    // The color tints an effect's particles. Only Green Day's mold shows them (green, like Green Day in the HUD);
    // the other effects are always given with their particles hidden.
    public static final RegistryObject<MobEffect> TIME_STOP = MOB_EFFECTS.register("time_stop",
            () -> new TimeStopEffect(MobEffectCategory.HARMFUL, 0));
    public static final RegistryObject<MobEffect> BOMB = MOB_EFFECTS.register("bomb",
            () -> new BombEffect(MobEffectCategory.HARMFUL, 0));
    public static final RegistryObject<MobEffect> GREEN_DAY = MOB_EFFECTS.register("green_day",
            () -> new GreenDayEffect(MobEffectCategory.HARMFUL, 0x00AA00));
    public static final RegistryObject<MobEffect> THREE_FREEZE = MOB_EFFECTS.register("three_freeze",
            () -> new ThreeFreezeEffect(MobEffectCategory.HARMFUL, 0));
    public static final RegistryObject<MobEffect> EPITAPH = MOB_EFFECTS.register("epitaph",
            () -> new KCEffect(MobEffectCategory.BENEFICIAL, 0));
    // Harmful: it used to be registered as beneficial, which matters for mods that cure bad effects.
    public static final RegistryObject<MobEffect> CONSTIPATION = MOB_EFFECTS.register("constipation",
            () -> new ConstipationEffect(MobEffectCategory.HARMFUL, 0));


    public static void register(IEventBus eventBus)
    {
        MOB_EFFECTS.register(eventBus);
    }
}
