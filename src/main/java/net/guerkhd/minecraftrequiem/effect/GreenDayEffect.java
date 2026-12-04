package net.guerkhd.minecraftrequiem.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class GreenDayEffect extends MobEffect
{
    public GreenDayEffect(MobEffectCategory mobEffectCategory, int color)
    {
        super(mobEffectCategory, color);
    }

    @Override
    public void applyEffectTick(LivingEntity plivingEntity, int pAmplifier)
    {
        if(!plivingEntity.level.isClientSide())
        {
            LivingEntity entity = plivingEntity; int amplifier = pAmplifier;
            // Poison one level weaker than the mold, renewed while it lasts.
            MobEffectInstance poison = entity.getEffect(MobEffects.POISON);
            if(amplifier > 0)
            {
                if(poison == null || poison.getAmplifier() < amplifier - 1)
                    entity.addEffect(new MobEffectInstance(MobEffects.POISON, 30, amplifier - 1));
            }
            else if(poison != null && poison.getDuration() <= 30) // only end its own short poison
            {
                entity.removeEffect(MobEffects.POISON);
            }
        }
        super.applyEffectTick(plivingEntity, pAmplifier);
    }

    @Override
    public boolean isDurationEffectTick(int pDuration, int pAmplifier)
    {
        return true;
    }
}
