package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * The visible stand: a body with the stand's own skin (RenderStand) that floats behind its user.
 *
 * 1.19 used an invisible zombie in dyed leather armor with NoAI, NoGravity, Silent and Invulnerable. None of these
 * flags exist in 1.7.10, so this is a small entity of its own that does nothing but follow its user.
 *
 * Each stand is an entity type of its own (the subclasses at the end, see StandType.getEntityName).
 */
public abstract class EntityStand extends EntityLiving
{
    private static final int DATA_OWNER = 20;

    private final StandType standType;
    /** Only on the copy that Highway to Hell's ability hits: the user, who takes the hit instead (hitUser). */
    private EntityPlayer takesHit;

    protected EntityStand(World level, StandType standType)
    {
        super(level);
        this.standType = standType;
        setSize(isChild() ? 0.3F : 0.6F, isChild() ? 0.9F : 1.8F);
        this.isImmuneToFire = true;
        this.noClip = false;
        // Highway to Hell is drawn above the hitbox; don't let it vanish at the screen edge.
        this.ignoreFrustumCheck = true;
    }

    public static EntityStand create(EntityPlayer owner, StandType standType)
    {
        EntityStand stand = (EntityStand) EntityList.createEntityByName(MinecraftRequiem.MOD_ID + "." + standType.getEntityName(), owner.worldObj);

        stand.setOwnerName(owner.getCommandSenderName());
        // Start on the spot behind the user: see followOwner for why the first move must not be needed.
        Vec3 behind = behindSpot(owner, 0.5);
        stand.setPosition(behind.xCoord, behind.yCoord, behind.zCoord);
        stand.rotationYaw = owner.rotationYaw;
        stand.rotationYawHead = owner.rotationYawHead;
        stand.renderYawOffset = owner.renderYawOffset;
        stand.setCanPickUpLoot(false);
        return stand;
    }

    /**
     * Highway to Hell's ability: the user hits themselves with what they hold, a real hit that the weapon works out
     * itself, crits and wear included. It lands on a copy of the stand outside the world, so area damage finds nobody
     * there. The copy passes it on as ordinary damage: a player's attack on a player is refused with PvP off, and
     * would have Guerk tools leech the user's own food.
     */
    public static void hitUser(EntityPlayerMP user)
    {
        EntityStand copy = new HighwayToHell(user.worldObj);
        copy.takesHit = user;
        // Weapons that add a share of their target's health (Draconic Evolution) get the user's.
        copy.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(user.getMaxHealth());
        copy.setHealth(user.getHealth());
        copy.setPosition(user.posX, -256, user.posZ);

        // The user's client swings the arm and tells the server, which shows it to the others, as with a click.
        user.playerNetServerHandler.sendPacket(new S0BPacketAnimation(user, 0));
        user.attackTargetEntityWithCurrentItem(copy);
        // Dead, so the user's tamed wolves don't go after it.
        copy.setDead();
    }

    @Override
    protected void entityInit()
    {
        super.entityInit();
        dataWatcher.addObject(DATA_OWNER, "");
    }

    public String getOwnerName()
    {
        return dataWatcher.getWatchableObjectString(DATA_OWNER);
    }

    public void setOwnerName(String name)
    {
        dataWatcher.updateObject(DATA_OWNER, name);
    }

    public StandType getStandType()
    {
        return standType;
    }

    /** Echoes is child-sized. */
    @Override
    public boolean isChild()
    {
        return standType == StandType.ECHOES;
    }

    @Override
    public void onUpdate()
    {
        super.onUpdate();
        // No AI turns the body, so it faces the same way as its user (rotationYaw is copied from them).
        renderYawOffset = rotationYaw;

        if(!worldObj.isRemote) followOwner();
    }

    private void followOwner()
    {
        EntityPlayer owner = worldObj.getPlayerEntityByName(getOwnerName());
        PlayerStand stand = owner != null ? PlayerStand.get(owner) : null;

        if(owner == null || stand == null || !stand.getStandActive() || stand.getStandEntity() != this || getDistanceSqToEntity(owner) > 50 * 50)
        {
            setDead();
            return;
        }

        extinguish();
        motionX = motionY = motionZ = 0;

        // The entity tracker swallows whatever an entity does in its first tick (EntityTrackerEntry only sends
        // movement once ticks > 0) and later only sends relative moves, so a first-tick move would leave the stand
        // misplaced on every client until the next forced teleport, up to 20 seconds later.
        if(ticksExisted <= 1) return;

        Vec3 move = behindMove(owner, 0.5);
        moveEntity(move.xCoord, move.yCoord, move.zCoord);

        rotationYaw = owner.rotationYaw;
        rotationPitch = owner.rotationPitch;
        rotationYawHead = owner.rotationYawHead;
        renderYawOffset = owner.renderYawOffset;
    }

    /**
     * Movement towards the spot 1.5 blocks behind the user.
     * Only the direction the user faces counts, not how far up or down they look: 1.19 used the look vector, which
     * pulled the stand into the user (and in front of the camera) when looking down.
     */
    private Vec3 behindMove(EntityPlayer target, double yOffset)
    {
        Vec3 spot = behindSpot(target, yOffset);
        return Vec3.createVectorHelper(spot.xCoord - posX, spot.yCoord - posY, spot.zCoord - posZ);
    }

    private static Vec3 behindSpot(EntityPlayer target, double yOffset)
    {
        float yaw = target.rotationYaw * (float) Math.PI / 180F;
        double x = target.posX + MathHelper.sin(yaw) * 1.5;
        double y = target.boundingBox.minY + yOffset;
        double z = target.posZ - MathHelper.cos(yaw) * 1.5;

        return Vec3.createVectorHelper(x, y, z);
    }

    // --- Everything below turns this into a harmless prop (1.19: NoAI, NoGravity, Silent, Invulnerable). ---

    @Override
    protected boolean isAIEnabled()
    {
        return true;
    }

    @Override
    protected void updateAITasks() {    }

    @Override
    protected void updateEntityActionState() {    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        return takesHit != null && takesHit.attackEntityFrom(DamageSource.generic, amount);
    }

    @Override
    public boolean isEntityInvulnerable()
    {
        return takesHit == null;
    }

    /**
     * See-through stands (and Sheer Heart Attack) are drawn in Forge's second entity pass, after water and glass.
     * In the first pass they would hide the water behind them, because their depth is already written when it's drawn.
     */
    public static int renderPass()
    {
        return MinecraftRequiemCommonConfig.STAND_OPACITY < 1f ? 1 : 0;
    }

    @Override
    public boolean shouldRenderInPass(int pass)
    {
        return pass == renderPass();
    }

    @Override
    public boolean canBeCollidedWith()
    {
        return false;
    }

    @Override
    public boolean canBePushed()
    {
        return false;
    }

    @Override
    protected void collideWithNearbyEntities() {    }

    @Override
    public void applyEntityCollision(Entity entity) {    }

    @Override
    protected void fall(float distance) {    }

    @Override
    protected String getLivingSound()
    {
        return null;
    }

    @Override
    protected String getHurtSound()
    {
        return null;
    }

    @Override
    protected String getDeathSound()
    {
        return null;
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {    }

    @Override
    protected boolean canDespawn()
    {
        return false;
    }

    /**
     * False on clients of players who can't see stands, so mods that show names or scan entities (Thaumcraft's
     * Thaumometer) give nothing away there.
     */
    public static boolean shownHere(Entity entity)
    {
        return !entity.worldObj.isRemote || MinecraftRequiem.proxy.canSeeStands();
    }

    @Override
    public String getCommandSenderName()
    {
        return shownHere(this) ? getStandType().getHudName() : "";
    }

    /**
     * The stand type is only written for Thaumcraft, which tells the stands apart by it (ThaumcraftCompat).
     */
    @Override
    public void writeEntityToNBT(NBTTagCompound nbt)
    {
        super.writeEntityToNBT(nbt);
        if(shownHere(this)) nbt.setString("Stand", getStandType().name());
    }

    /**
     * Not saved with the chunk; StandManager spawns a new one when needed.
     */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound nbt)
    {
        return false;
    }

    public static class TheWorld extends EntityStand { public TheWorld(World level) { super(level, StandType.THE_WORLD); } }
    public static class D4C extends EntityStand { public D4C(World level) { super(level, StandType.D4C); } }
    public static class MagiciansRed extends EntityStand { public MagiciansRed(World level) { super(level, StandType.MAGICIANS_RED); } }
    public static class CMoon extends EntityStand { public CMoon(World level) { super(level, StandType.C_MOON); } }
    public static class WeatherReport extends EntityStand { public WeatherReport(World level) { super(level, StandType.WEATHER_REPORT); } }
    public static class Echoes extends EntityStand { public Echoes(World level) { super(level, StandType.ECHOES); } }
    public static class HighwayToHell extends EntityStand { public HighwayToHell(World level) { super(level, StandType.HIGHWAY_TO_HELL); } }
    public static class KillerQueen extends EntityStand { public KillerQueen(World level) { super(level, StandType.KILLER_QUEEN); } }
    public static class KingCrimson extends EntityStand { public KingCrimson(World level) { super(level, StandType.KING_CRIMSON); } }
    public static class GreenDay extends EntityStand { public GreenDay(World level) { super(level, StandType.GREEN_DAY); } }
}
