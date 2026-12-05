package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandMath;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The visible stand: a body with the stand's own skin (StandRenderer) that floats behind its user.
 * Used to be an invisible zombie in dyed leather armor with NoAI, NoGravity, Silent and Invulnerable.
 */
public class StandEntity extends Mob
{
    private final StandType standType;
    @Nullable private UUID ownerId;
    /** Only on the copy that Highway to Hell's ability hits: the user, who takes the hit instead (hitUser). */
    @Nullable private ServerPlayer takesHit;

    public StandEntity(EntityType<? extends StandEntity> type, Level level, StandType standType)
    {
        super(type, level);
        this.standType = standType;
        refreshDimensions(); // Echoes is small (isBaby)
        setNoGravity(true);
        setInvulnerable(true);
        setSilent(true);
    }

    public static StandEntity create(ServerPlayer owner, StandType standType)
    {
        StandEntity stand = ModEntities.STANDS.get(standType).get().create(owner.level);
        stand.ownerId = owner.getUUID();
        Vec3 spot = followSpot(owner);
        stand.moveTo(spot.x, spot.y, spot.z, owner.getYRot(), owner.getXRot());
        stand.setYHeadRot(owner.getYHeadRot());
        stand.setYBodyRot(owner.getYRot());
        return stand;
    }

    /**
     * Highway to Hell's ability: the user hits themselves with what they hold, a real hit that the weapon works out
     * itself, attack cooldown, crits and wear included. It lands on a copy of the stand outside the world, so sweeps and
     * other area damage find nobody there. The copy passes it on as ordinary damage: a player's attack on a player is
     * refused with PvP off, and would have Guerk tools leech the user's own food.
     */
    public static void hitUser(ServerPlayer user)
    {
        StandEntity copy = ModEntities.STANDS.get(StandType.HIGHWAY_TO_HELL).get().create(user.level);
        copy.takesHit = user;
        copy.setInvulnerable(false);
        // Weapons that add a share of their target's health get the user's.
        copy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(user.getMaxHealth());
        copy.setHealth(user.getHealth());
        copy.setPos(user.getX(), -256, user.getZ());

        // The user's client swings the arm and tells the server, which shows it to the others, as with a click.
        user.connection.send(new ClientboundAnimatePacket(user, ClientboundAnimatePacket.SWING_MAIN_HAND));
        user.attack(copy);
        // Removed, so the user's tamed wolves don't go after it.
        copy.discard();
    }

    public StandType getStandType()
    {
        return standType;
    }

    /** Echoes Act 3 is small. */
    @Override
    public boolean isBaby()
    {
        return standType == StandType.ECHOES;
    }

    @Override
    public void tick()
    {
        super.tick();
        if(!level.isClientSide()) followOwner();
    }

    private void followOwner()
    {
        Player owner = ownerId == null ? null : level.getPlayerByUUID(ownerId);
        PlayerStand stand = owner != null ? PlayerStand.get(owner) : null;
        if(owner == null || !owner.isAlive() || stand == null || !stand.getStandActive() || stand.getStandEntity() != this
                || distanceToSqr(owner) > 50 * 50)
        {
            discard();
            return;
        }

        clearFire();
        // Half the way per tick to the spot behind the user, so it trails a little.
        setPos(position().add(followSpot(owner).subtract(position()).scale(0.5)));
        setYRot(owner.getYRot());
        setXRot(owner.getXRot());
        setYHeadRot(owner.getYHeadRot());
        setYBodyRot(owner.getYRot());
    }

    /**
     * 1.5 blocks behind the user and half a block up. Only the direction the user faces counts, not how far up or down
     * they look: the look vector pulled the stand into the user (and in front of the camera) when looking down.
     */
    private static Vec3 followSpot(Player owner)
    {
        return StandMath.behind(owner, 1.5).add(0, 0.5, 0);
    }

    /**
     * Highway to Hell is drawn above the hitbox; don't let it vanish at the screen edge.
     */
    @Override
    public AABB getBoundingBoxForCulling()
    {
        return getStandType() == StandType.HIGHWAY_TO_HELL ? getBoundingBox().inflate(0.5).expandTowards(0, 1, 0) : super.getBoundingBoxForCulling();
    }

    // Everything below turns this into a harmless prop: not saved, not hit, not pushed, never despawned.

    @Override
    public boolean shouldBeSaved()
    {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount)
    {
        return takesHit != null && takesHit.hurt(DamageSource.GENERIC, amount);
    }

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
    public boolean removeWhenFarAway(double distance)
    {
        return false;
    }

    @Override
    public boolean shouldShowName()
    {
        return false;
    }
}
