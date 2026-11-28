package net.guerkhd.minecraftrequiem.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/**
 * Stands and Sheer Heart Attack: drawn see-through, as solid as the client setting standOpacity says.
 * Below 1 the entities render in Forge's second entity pass (EntityStand.renderPass), after water and glass,
 * so these show through them instead of getting holes cut into them.
 */
@SideOnly(Side.CLIENT)
public abstract class RenderSeeThrough extends RenderLiving
{
    protected RenderSeeThrough(ModelBase model, float shadowSize)
    {
        super(model, shadowSize);
    }

    public static float opacity()
    {
        return Math.max(0.1f, Math.min(1f, MinecraftRequiemCommonConfig.STAND_OPACITY));
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale)
    {
        float opacity = opacity();
        if(opacity >= 1f)
        {
            super.renderModel(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
            return;
        }

        bindEntityTexture(entity);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1f, 1f, 1f, opacity);
        mainModel.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
        GL11.glColor4f(1f, 1f, 1f, 1f);
        GL11.glDisable(GL11.GL_BLEND);
    }
}
