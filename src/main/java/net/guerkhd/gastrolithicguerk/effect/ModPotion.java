package net.guerkhd.gastrolithicguerk.effect;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Base class for the mod's effects (1.19: MobEffect), with their own icon.
 */
public class ModPotion extends Potion
{
    private final ResourceLocation icon;

    public ModPotion(int id, boolean isBadEffect, int color, String name)
    {
        super(id, isBadEffect, color);
        setPotionName("effect." + GastrolithicGuerk.MOD_ID + "." + name);
        this.icon = new ResourceLocation(GastrolithicGuerk.MOD_ID, "textures/mob_effect/" + name + ".png");
    }

    @Override
    public boolean isReady(int duration, int amplifier)
    {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasStatusIcon()
    {
        // The vanilla icon sheet is not used, see renderInventoryEffect.
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc)
    {
        mc.getTextureManager().bindTexture(icon);
        GL11.glColor4f(1f, 1f, 1f, 1f);

        // Same spot and size as vanilla effect icons.
        double left = x + 6, top = y + 7, size = 18;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(left, top + size, 0, 0, 1);
        tessellator.addVertexWithUV(left + size, top + size, 0, 1, 1);
        tessellator.addVertexWithUV(left + size, top, 0, 1, 0);
        tessellator.addVertexWithUV(left, top, 0, 0, 0);
        tessellator.draw();
    }
}
