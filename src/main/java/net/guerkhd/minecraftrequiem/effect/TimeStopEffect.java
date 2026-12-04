package net.guerkhd.minecraftrequiem.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

public class TimeStopEffect extends MobEffect
{
    /** Where each frozen entity is held, and when it last was. Server only. */
    private static final Map<LivingEntity, FrozenAt> FROZEN = new WeakHashMap<>();
    private record FrozenAt(Vec3 pos, long lastTick) { }

    public TimeStopEffect(MobEffectCategory category, int color) { super(category, color); }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier)
    {
        if(entity.level.isClientSide()) return;

        long now = entity.level.getGameTime();
        FrozenAt frozen = FROZEN.get(entity);
        // A new time stop (not running since the last tick) starts at the current position.
        Vec3 pos = (frozen == null || now - frozen.lastTick() > 1) ? entity.position() : frozen.pos();
        FROZEN.put(entity, new FrozenAt(pos, now));

        entity.teleportTo(pos.x, pos.y, pos.z); // for players with a position packet
        entity.setDeltaMovement(Vec3.ZERO);
        entity.resetFallDistance();             // hanging in the air doesn't count as falling
        if(entity instanceof Mob mob) mob.getNavigation().stop();
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) { return true; }
}
