package net.guerkhd.minecraftrequiem.stand;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class StandMath
{
    private StandMath() { }

    /** The spot `distance` blocks behind an entity, no matter how far up or down it looks. */
    public static Vec3 behind(LivingEntity target, double distance)
    {
        float yaw = target.getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(target.getX() + Mth.sin(yaw) * distance, target.getY(), target.getZ() - Mth.cos(yaw) * distance);
    }
}
