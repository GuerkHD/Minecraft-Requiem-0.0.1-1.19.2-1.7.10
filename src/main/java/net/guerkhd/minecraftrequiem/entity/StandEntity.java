package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.stand.StandType;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static net.guerkhd.minecraftrequiem.stand.StandMath.behind;

//SNIPPET:22
public class StandEntity extends Mob
{
    private static final EntityDataAccessor<Integer> DATA_TYPE =
            SynchedEntityData.defineId(StandEntity.class, EntityDataSerializers.INT);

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
        stand.moveTo(behind(owner, 1.5).add(0, 0.5, 0));
        return stand;
    }

    @Override
    protected void defineSynchedData()
    {
        super.defineSynchedData();
        entityData.define(DATA_TYPE, StandType.UNKNOWN.ordinal());
    }

    public StandType getStandType() { return StandType.byId(entityData.get(DATA_TYPE)); }

    @Override
    public void tick()
    {
        super.tick();
        if(level.isClientSide()) return;

        Player owner = ownerId == null ? null : level.getPlayerByUUID(ownerId);
        if(owner == null || !owner.isAlive()) { discard(); return; } // kein verwaister Stand

        // Folgen: halber Weg pro Tick zum Punkt 1,5 Blöcke hinter dem Besitzer, nur nach Yaw (Fehler 21)
        Vec3 target = behind(owner, 1.5).add(0, 0.5, 0);
        setPos(position().add(target.subtract(position()).scale(0.5)));
        setYRot(owner.getYRot());
        yBodyRot = yHeadRot = owner.getYRot();
    }

    // Nicht speichern, nicht treffbar, nicht schiebbar, nicht despawnen
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean hurt(DamageSource source, float amount) { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity entity) { }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
}
