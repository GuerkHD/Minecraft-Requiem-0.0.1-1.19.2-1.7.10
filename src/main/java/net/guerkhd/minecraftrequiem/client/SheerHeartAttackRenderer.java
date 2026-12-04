package net.guerkhd.minecraftrequiem.client;

import net.guerkhd.minecraftrequiem.entity.SheerHeartAttack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Sheer Heart Attack as a baby sea turtle, see-through and only for those who may see stands (SeeThrough).
 */
public class SheerHeartAttackRenderer extends MobRenderer<SheerHeartAttack, SheerHeartAttackModel>
{
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/turtle/big_sea_turtle.png");

    public SheerHeartAttackRenderer(EntityRendererProvider.Context context)
    {
        super(context, new SheerHeartAttackModel(context.bakeLayer(ModelLayers.TURTLE)), 0.35f);
    }

    @Override
    public ResourceLocation getTextureLocation(SheerHeartAttack heartAttack)
    {
        return TEXTURE;
    }

    @Override
    public boolean shouldRender(SheerHeartAttack heartAttack, Frustum frustum, double x, double y, double z)
    {
        return SeeThrough.visibleToMe() && super.shouldRender(heartAttack, frustum, x, y, z);
    }

    @Override
    protected RenderType getRenderType(SheerHeartAttack heartAttack, boolean bodyVisible, boolean translucent, boolean glowing)
    {
        return RenderType.entityTranslucent(getTextureLocation(heartAttack));
    }

    @Override
    protected boolean shouldShowName(SheerHeartAttack heartAttack)
    {
        return false;
    }
}
