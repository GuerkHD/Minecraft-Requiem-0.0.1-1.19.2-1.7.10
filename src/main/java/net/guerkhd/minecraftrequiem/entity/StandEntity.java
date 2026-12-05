package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.client.SeeThrough;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandMath;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
    /** Which stand it is, so the client can pick the skin and model. */
    private static final EntityDataAccessor<Integer> DATA_TYPE = SynchedEntityData.defineId(StandEntity.class, EntityDataSerializers.INT);

    @Nullable private UUID ownerId;

    public StandEntity(EntityType<? extends StandEntity> type, Level level)
    {
        super(type, level);
        setNoGravity(true);
        setInvulnerable(true);
        setSilent(true);
    }

    public static StandEntity create(ServerPlayer owner, StandType standType)
    {
        StandEntity stand = new StandEntity(ModEntities.STAND.get(), owner.level);
        stand.ownerId = owner.getUUID();
        stand.entityData.set(DATA_TYPE, standType.ordinal());
        Vec3 spot = followSpot(owner);
        stand.moveTo(spot.x, spot.y, spot.z, owner.getYRot(), owner.getXRot());
        stand.setYHeadRot(owner.getYHeadRot());
        stand.setYBodyRot(owner.getYRot());
        return stand;
    }

    @Override
    protected void defineSynchedData()
    {
        super.defineSynchedData();
        entityData.define(DATA_TYPE, StandType.UNKNOWN.ordinal());
    }

    public StandType getStandType()
    {
        return StandType.byId(entityData.get(DATA_TYPE));
    }

    /** Echoes Act 3 is small. */
    @Override
    public boolean isBaby()
    {
        return getStandType() == StandType.ECHOES;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key)
    {
        super.onSyncedDataUpdated(key);
        if(DATA_TYPE.equals(key)) refreshDimensions();
    }

    @Override
    public void tick()
    {
        super.tick();
        if(!level.isClientSide()) followOwner();
        // Health bar mods (Neat, Jade) show an entity's custom name, otherwise its type: "Stand". Clients that may see
        // stands give it the stand's name; the server never sends it, so nobody else learns it.
        else setCustomName(SeeThrough.visibleToMe() ? Component.literal(getStandType().getHudName()) : null);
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
        return false;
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
