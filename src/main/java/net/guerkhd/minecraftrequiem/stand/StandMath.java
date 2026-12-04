package net.guerkhd.minecraftrequiem.stand;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class StandMath
{
    private StandMath() { }

    /** Der Punkt `distance` Blöcke hinter einem Entity, unabhängig davon, wohin es nach oben oder unten schaut. */
    public static Vec3 behind(LivingEntity target, double distance)
    {
        float yaw = target.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(target.getX() + Mth.sin(yaw) * distance, target.getY(), target.getZ() - Mth.cos(yaw) * distance);
    }
}
