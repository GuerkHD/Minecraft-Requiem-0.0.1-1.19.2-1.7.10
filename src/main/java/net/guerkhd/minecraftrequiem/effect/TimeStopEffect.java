package net.guerkhd.minecraftrequiem.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

//SNIPPET:07
public class TimeStopEffect extends MobEffect
{
    /** Wo jedes eingefrorene Entity festgehalten wird, und wann zuletzt. Nur Server. */
    private static final Map<LivingEntity, FrozenAt> FROZEN = new WeakHashMap<>();
    private record FrozenAt(Vec3 pos, long lastTick) { }

    public TimeStopEffect(MobEffectCategory category, int color) { super(category, color); }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier)
    {
        if(entity.level.isClientSide()) return;

        long now = entity.level.getGameTime();
        FrozenAt frozen = FROZEN.get(entity);
        // Ein neuer Zeitstopp (nicht seit dem letzten Tick laufend) beginnt an der aktuellen Position.
        Vec3 pos = (frozen == null || now - frozen.lastTick() > 1) ? entity.position() : frozen.pos();
        FROZEN.put(entity, new FrozenAt(pos, now));

        entity.teleportTo(pos.x, pos.y, pos.z); // bei Spielern mit Positionspaket
        entity.setDeltaMovement(Vec3.ZERO);
        entity.resetFallDistance();             // Hängen in der Luft zählt nicht als Fallen
        if(entity instanceof Mob mob) mob.getNavigation().stop();
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) { return true; }
}
