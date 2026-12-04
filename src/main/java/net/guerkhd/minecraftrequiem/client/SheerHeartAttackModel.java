package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.entity.SheerHeartAttack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Sheer Heart Attack as in the series: a small tank with a skull on the front, a dome, tracks and a knob on the back.
 * Living entity models are drawn with y = 24 at the ground; the front faces -z. Texture 64x32.
 */
public class SheerHeartAttackModel extends EntityModel<SheerHeartAttack>
{
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(MinecraftRequiem.MOD_ID, "sheer_heart_attack"), "main");

    private final ModelPart root;

    public SheerHeartAttackModel(ModelPart root)
    {
        super(net.minecraft.client.renderer.RenderType::entityTranslucent);
        this.root = root;
    }

    public static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0, 0).addBox(-3, 18, -3, 6, 4, 7), PartPose.ZERO);
        root.addOrReplaceChild("dome", CubeListBuilder.create().texOffs(0, 11).addBox(-2, 16, -2, 4, 2, 5), PartPose.ZERO);
        root.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(26, 0).addBox(-2, 17, -4, 4, 4, 1), PartPose.ZERO);
        root.addOrReplaceChild("left_track", CubeListBuilder.create().texOffs(26, 8).addBox(3, 20, -4, 2, 4, 8), PartPose.ZERO);
        root.addOrReplaceChild("right_track", CubeListBuilder.create().texOffs(26, 8).mirror().addBox(-5, 20, -4, 2, 4, 8), PartPose.ZERO);
        root.addOrReplaceChild("knob", CubeListBuilder.create().texOffs(50, 0).addBox(1.5F, 13, 1, 1, 3, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(SheerHeartAttack heartAttack, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha)
    {
        root.render(poseStack, consumer, light, overlay, red, green, blue, alpha * SeeThrough.opacity());
    }
}
