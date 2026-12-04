package net.guerkhd.minecraftrequiem.effect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;

/**
 * Killer Queen's bomb. The target remembers who placed it: only that player keeps it alive and can detonate it.
 * In 1.19 every Killer Queen user detonated every bomb within 50 blocks.
 */
public class BombEffect extends ModPotion
{
    private static final String BOMBER = "MinecraftRequiemBomber";

    public BombEffect(int id, boolean isBadEffect, int color)
    {
        super(id, isBadEffect, color, "bomb");
    }

    public static void place(EntityLivingBase target, EntityPlayer bomber)
    {
        target.getEntityData().setString(BOMBER, bomber.getUniqueID().toString());
        target.addPotionEffect(new PotionEffect(ModEffects.BOMB.id, 20, 0));
    }

    public static boolean isBombOf(EntityLivingBase target, EntityPlayer player)
    {
        return target.isPotionActive(ModEffects.BOMB) && player.getUniqueID().toString().equals(target.getEntityData().getString(BOMBER));
    }

    public static void remove(EntityLivingBase target)
    {
        target.removePotionEffect(ModEffects.BOMB.id);
        target.getEntityData().removeTag(BOMBER);
    }
}
