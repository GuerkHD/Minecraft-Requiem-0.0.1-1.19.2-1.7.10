package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Killer Queen's second bomb, drawn as a baby turtle (SheerHeartAttackRenderer). It used to be a real baby turtle with
 * NoAI and a name tag; this one can't grow up, isn't targeted by zombies and skeletons, and has no name tag.
 * It stays where it was placed and disappears once it no longer carries the Bomb effect.
 * Part of Killer Queen, so only stand users see it.
 */
public class SheerHeartAttack extends Mob
{
    public SheerHeartAttack(EntityType<? extends SheerHeartAttack> type, Level level)
    {
        super(type, level);
        setInvulnerable(true);
        setSilent(true);
        setPersistenceRequired();
    }

    /**
     * Facing its user, so the head is seen from the front.
     */
    public static SheerHeartAttack create(ServerLevel level, Vec3 pos, float yaw)
    {
        SheerHeartAttack heartAttack = new SheerHeartAttack(ModEntities.SHEER_HEART_ATTACK.get(), level);
        heartAttack.moveTo(pos.x, pos.y, pos.z, yaw, 0);
        heartAttack.setYHeadRot(yaw);
        heartAttack.setYBodyRot(yaw);
        return heartAttack;
    }

    @Override
    public void tick()
    {
        super.tick();
        if(!level.isClientSide() && !hasEffect(ModEffects.BOMB.get())) discard();
    }

    @Override
    public boolean isBaby()
    {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount)
    {
        return false;
    }

    /**
     * Like the stands it can't be hit or clicked, and arrows fly through it: no invisible wall for those who can't see it.
     */
    @Override
    public boolean isPickable()
    {
        return false;
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {    }

    @Override
    public void travel(Vec3 travelVector) {    }

    @Override
    public boolean canBeLeashed(Player player)
    {
        return false;
    }

    @Override
    public boolean shouldShowName()
    {
        return false;
    }
}
