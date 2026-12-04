package net.guerkhd.minecraftrequiem.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.guerkhd.minecraftrequiem.entity.SheerHeartAttack;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The turtle model (TurtleModel's layer and baby proportions), always as a baby, see-through.
 * TurtleModel itself only takes real turtles.
 */
public class SheerHeartAttackModel extends QuadrupedModel<SheerHeartAttack>
{
    public SheerHeartAttackModel(ModelPart root)
    {
        super(root, true, 120.0F, 0.0F, 9.0F, 6.0F, 120);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha)
    {
        super.renderToBuffer(poseStack, consumer, light, overlay, red, green, blue, alpha * SeeThrough.opacity());
    }
}
