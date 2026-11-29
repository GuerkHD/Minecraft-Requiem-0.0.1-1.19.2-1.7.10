package net.guerkhd.minecraftrequiem.entity;

import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.event.ModEvents;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Killer Queen's second bomb. 1.19 used a baby turtle (NoAI, Silent, Invulnerable); turtles don't exist in 1.7.10.
 * It stays where it was placed and disappears once it no longer carries the Bomb effect, or once no Killer Queen
 * with a placed bomb is within 50 blocks.
 * Part of Killer Queen, so only stand users see it (RenderSeeThrough), and it has no name tag.
 */
public class EntitySheerHeartAttack extends EntityLiving
{
    public EntitySheerHeartAttack(World level)
    {
        super(level);
        setSize(0.5F, 0.5F);
        this.isImmuneToFire = true;
    }

    @Override
    public void onUpdate()
    {
        super.onUpdate();
        // No AI turns the body, so keep it facing where it was placed (towards its user).
        renderYawOffset = rotationYaw;

        if(!worldObj.isRemote && (!isPotionActive(ModEffects.BOMB) || ticksExisted % 20 == 0 && !killerQueenNearby())) setDead();
        if(worldObj.isRemote) EntityStand.placeHitbox(this);
    }

    /**
     * Normally the Bomb effect runs out a second after Killer Queen is gone; this also covers longer ones (/summon).
     */
    private boolean killerQueenNearby()
    {
        for(Object player : worldObj.getEntitiesWithinAABB(EntityPlayer.class, boundingBox.expand(50, 50, 50)))
        {
            if(ModEvents.getBomb((EntityPlayer) player)) return true;
        }
        return false;
    }

    @Override
    public String getCommandSenderName()
    {
        return EntityStand.shownHere(this) ? super.getCommandSenderName() : "";
    }

    /**
     * Only for Thaumcraft's entity aspects (ThaumcraftCompat).
     */
    @Override
    public void writeEntityToNBT(NBTTagCompound nbt)
    {
        super.writeEntityToNBT(nbt);
        if(EntityStand.shownHere(this)) nbt.setString("Stand", "SHEER_HEART_ATTACK");
    }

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
        return false;
    }

    @Override
    public boolean shouldRenderInPass(int pass)
    {
        return pass == EntityStand.renderPass(); // see-through like the stands
    }

    @Override
    public boolean isEntityInvulnerable()
    {
        return true;
    }

    @Override
    public boolean allowLeashing()
    {
        return false;
    }

    /**
     * Like the stands it can't be hit or clicked, and arrows fly through it: no invisible wall for those who can't see it.
     */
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
}
