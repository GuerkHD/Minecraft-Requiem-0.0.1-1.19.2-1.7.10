package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

//SNIPPET:25b
public class StandRenderer extends HumanoidMobRenderer<StandEntity, StandModel>
{
    private final Map<StandType, StandModel> models = new EnumMap<>(StandType.class);
    private final StandModel baseModel;

    public StandRenderer(EntityRendererProvider.Context context)
    {
        super(context, new StandModel(context.bakeLayer(StandModel.BASE)), 0.3f);
        baseModel = model;
        models.put(StandType.D4C, new StandModel(context.bakeLayer(StandModel.D4C)));
        models.put(StandType.KILLER_QUEEN, new StandModel(context.bakeLayer(StandModel.KILLER_QUEEN)));
        models.put(StandType.MAGICIANS_RED, new StandModel(context.bakeLayer(StandModel.MAGICIANS_RED)));
    }

    @Override
    public void render(StandEntity stand, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light)
    {
        model = models.getOrDefault(stand.getStandType(), baseModel);
        super.render(stand, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    protected void scale(StandEntity stand, PoseStack poseStack, float partialTick)
    {
        if(stand.getStandType() == StandType.ECHOS) poseStack.scale(0.6f, 0.6f, 0.6f); // Echos bleibt klein
    }

    @Override
    public ResourceLocation getTextureLocation(StandEntity stand)
    {
        return new ResourceLocation(MinecraftRequiem.MOD_ID,
                "textures/entity/stand/" + stand.getStandType().name().toLowerCase(Locale.ROOT) + ".png");
    }

    //SNIPPET:38
    @Override
    public boolean shouldRender(StandEntity entity, Frustum frustum, double x, double y, double z)
    {
        return ClientStandData.getStandUser() && super.shouldRender(entity, frustum, x, y, z);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(StandEntity entity, boolean bodyVisible, boolean translucent, boolean glowing)
    {
        return RenderType.entityTranslucent(getTextureLocation(entity));
    }
}
