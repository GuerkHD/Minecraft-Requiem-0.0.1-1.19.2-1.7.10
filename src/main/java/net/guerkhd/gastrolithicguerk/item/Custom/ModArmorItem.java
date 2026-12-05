package net.guerkhd.gastrolithicguerk.item.Custom;

import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/**
 * Armor with its texture in this mod, named after the material like in 1.19 (guerk -> guerk_layer_1.png).
 */
public class ModArmorItem extends ItemArmor
{
    public ModArmorItem(ArmorMaterial material, int armorType)
    {
        super(material, 0, armorType);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type)
    {
        return GastrolithicGuerk.MOD_ID + ":textures/models/armor/" + getArmorMaterial().name().toLowerCase() + "_layer_" + (armorType == 2 ? 2 : 1) + ".png";
    }
}
