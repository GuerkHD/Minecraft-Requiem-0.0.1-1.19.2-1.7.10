package net.guerkhd.minecraftrequiem.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.minecraftrequiem.client.ClientStandData;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/**
 * Stands and Sheer Heart Attack: drawn see-through, as solid as the client setting standOpacity says, without a name
 * tag and, like in the series, only for players who have a stand themselves (server setting onlyStandUsersSeeStands).
 * Below opacity 1 the entities render in Forge's second entity pass (EntityStand.renderPass), after water and glass,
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

    /**
     * Server setting (sent on join): players without a stand don't see stands.
     */
    public static boolean visibleToMe()
    {
        return ClientStandData.getStandUser() || !ClientStandData.getOnlyUsersSeeStands();
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks)
    {
        if(visibleToMe()) super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    public void doRenderShadowAndFire(Entity entity, double x, double y, double z, float yaw, float partialTicks)
    {
        // Drawn separately from the model: without this, a hidden stand would still give itself away by its shadow.
        if(visibleToMe()) super.doRenderShadowAndFire(entity, x, y, z, yaw, partialTicks);
    }

    /**
     * No name tag, not even with a custom name: a stand is recognised by its looks.
     */
    @Override
    protected boolean func_110813_b(EntityLiving entity)
    {
        return false;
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
