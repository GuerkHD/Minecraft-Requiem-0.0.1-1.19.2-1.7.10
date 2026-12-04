package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

/**
 * Draws each stand with its own skin and model, see-through, without a name tag and only for players who may see
 * stands (SeeThrough). Used to be an invisible zombie in dyed leather armor.
 */
public class StandRenderer extends MobRenderer<StandEntity, EntityModel<StandEntity>>
{
    private final Map<StandType, EntityModel<StandEntity>> models = new EnumMap<>(StandType.class);

    public StandRenderer(EntityRendererProvider.Context context)
    {
        super(context, new StandModel(context.bakeLayer(StandModel.BASE)), 0.3f);
        for(StandType standType : StandType.values())
        {
            if(standType.hasStandEntity()) models.put(standType, model);
        }
        models.put(StandType.D4C, new StandModel(context.bakeLayer(StandModel.D4C)));
        models.put(StandType.KILLER_QUEEN, new StandModel(context.bakeLayer(StandModel.KILLER_QUEEN)));
        models.put(StandType.MAGICIANS_RED, new StandModel(context.bakeLayer(StandModel.MAGICIANS_RED)));
        models.put(StandType.HIGHWAY_TO_HELL, new HighwayToHellModel(context.bakeLayer(HighwayToHellModel.LAYER)));
    }

    @Override
    public void render(StandEntity stand, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light)
    {
        EntityModel<StandEntity> standModel = models.get(stand.getStandType());
        // Nothing to draw until the server has told the client which stand it is.
        if(standModel == null) return;
        model = standModel;
        super.render(stand, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(StandEntity stand)
    {
        return stand.getStandType().getSkin();
    }

    @Override
    public boolean shouldRender(StandEntity stand, Frustum frustum, double x, double y, double z)
    {
        return SeeThrough.visibleToMe() && super.shouldRender(stand, frustum, x, y, z);
    }

    @Override
    protected RenderType getRenderType(StandEntity stand, boolean bodyVisible, boolean translucent, boolean glowing)
    {
        return RenderType.entityTranslucent(getTextureLocation(stand));
    }

    @Override
    protected boolean shouldShowName(StandEntity stand)
    {
        return false;
    }
}
