package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Highway to Hell as in the series: four protrusions with small propellers on their ends, purple. Here they grow out
 * of a small bulb that floats behind and a bit above its user's head, held up by the spinning propellers (neighbours turn opposite
 * ways, like a quadcopter's).
 * Living entity models are drawn with y = 24 at the ground, -y is up; the texture is 64x64 (tools/stand_textures.py),
 * its bottom right 16x16 corner is the HUD icon.
 */
public class HighwayToHellModel extends EntityModel<StandEntity>
{
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(MinecraftRequiem.MOD_ID, "stand"), "highway_to_hell");

    private static final float TILT = 0.7F;           // the stalks lean 40 degrees outwards
    private static final float BLADE_PITCH = 0.35F;
    private static final float SPIN = 1.1F;           // radians per tick, a bit over 3 turns a second
    private static final float BOB = 0.8F;            // up and down, in model pixels
    private static final float SIZE = 0.6F;           // drawn smaller than it is built
    private static final float BULB_Y = 12F;          // the bulb's middle in the parts below
    private static final float HOVER_Y = -6F;         // where the bulb is drawn: 24 - HOVER_Y = 30 pixels above the
                                                      // entity, which floats half a block up, so a bit above its user's head

    private final ModelPart root;
    private final ModelPart[] propellers = new ModelPart[4];
    private float age;

    public HighwayToHellModel(ModelPart root)
    {
        super(net.minecraft.client.renderer.RenderType::entityTranslucent);
        this.root = root;
        for(int i = 0; i < 4; i++) propellers[i] = root.getChild("stalk" + i).getChild("propeller");
    }

    public static LayerDefinition createLayer()
    {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // The bulb, rounded off with a smaller plate above and below.
        PartDefinition bulb = root.addOrReplaceChild("bulb", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, 9F, -3F, 6, 6, 6), PartPose.ZERO);
        bulb.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 12).addBox(-2F, 8F, -2F, 4, 1, 4), PartPose.ZERO);
        bulb.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(16, 12).addBox(-2F, 15F, -2F, 4, 1, 4), PartPose.ZERO);

        for(int i = 0; i < 4; i++)
        {
            // Diagonal directions, out of the bulb's upper corners.
            float yaw = (float) Math.PI / 4F + i * (float) Math.PI / 2F;
            float cornerX = -2F * Math.signum(Mth.sin(yaw));
            float cornerZ = -2F * Math.signum(Mth.cos(yaw));

            PartDefinition stalk = root.addOrReplaceChild("stalk" + i, CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, -7F, -0.5F, 1, 7, 1),
                    PartPose.offsetAndRotation(cornerX, 10F, cornerZ, TILT, yaw, 0F));
            stalk.addOrReplaceChild("knob", CubeListBuilder.create().texOffs(28, 0).addBox(-1F, -9F, -1F, 2, 2, 2), PartPose.ZERO);

            // The propeller turns around the stalk.
            PartDefinition propeller = stalk.addOrReplaceChild("propeller", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -2F, -0.5F, 1, 2, 1),
                    PartPose.offset(0F, -9F, 0F));
            propeller.addOrReplaceChild("blade0", CubeListBuilder.create().texOffs(40, 0).addBox(0.5F, -0.5F, -1F, 3, 1, 2),
                    PartPose.offsetAndRotation(0F, -1.5F, 0F, BLADE_PITCH, 0F, 0F));
            propeller.addOrReplaceChild("blade1", CubeListBuilder.create().texOffs(40, 0).addBox(-3.5F, -0.5F, -1F, 3, 1, 2),
                    PartPose.offsetAndRotation(0F, -1.5F, 0F, -BLADE_PITCH, 0F, 0F));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(StandEntity stand, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch)
    {
        age = ageInTicks;
        for(int i = 0; i < 4; i++)
        {
            float spin = ageInTicks * SPIN + i * 0.8F;
            propellers[i].yRot = i % 2 == 0 ? spin : -spin;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha)
    {
        poseStack.pushPose();
        poseStack.translate(0, (HOVER_Y + Mth.sin(age * 0.1F) * BOB) / 16F, 0);
        poseStack.scale(SIZE, SIZE, SIZE);
        poseStack.translate(0, -BULB_Y / 16F, 0);
        root.render(poseStack, consumer, light, overlay, red, green, blue, alpha * SeeThrough.opacity());
        poseStack.popPose();
    }
}
