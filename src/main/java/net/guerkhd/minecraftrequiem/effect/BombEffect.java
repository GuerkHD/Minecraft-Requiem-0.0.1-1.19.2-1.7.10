package net.guerkhd.minecraftrequiem.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BombEffect extends MobEffect
{
    public BombEffect(MobEffectCategory mobEffectCategory, int color)
    {
        super(mobEffectCategory, color);
    }

    @Override
    public void applyEffectTick(LivingEntity plivingEntity, int pAmplifier)
    {
        if(!plivingEntity.level.isClientSide())
        {
            //Nothing to see here
        }
        super.applyEffectTick(plivingEntity, pAmplifier);
    }

    //SNIPPET:B1
    /** Das Ziel merkt sich, wer die Bombe gelegt hat (in getPersistentData, wird mit dem Entity gespeichert). */
    private static final String BOMBER = "minecraftrequiem_bomber";

    public static void place(LivingEntity target, Player bomber)
    {
        target.getPersistentData().putUUID(BOMBER, bomber.getUUID());
        target.addEffect(new MobEffectInstance(ModEffects.BOMB.get(), 20, 0, false, false, true));
    }

    public static boolean isBombOf(LivingEntity target, Player player)
    {
        return target.hasEffect(ModEffects.BOMB.get()) && target.getPersistentData().hasUUID(BOMBER)
                && target.getPersistentData().getUUID(BOMBER).equals(player.getUUID());
    }

    public static void remove(LivingEntity target)
    {
        target.removeEffect(ModEffects.BOMB.get());
        target.getPersistentData().remove(BOMBER);
    }
    //END

    @Override
    public boolean isDurationEffectTick(int pDuration, int pAmplifier)
    {
        return true;
    }
}
