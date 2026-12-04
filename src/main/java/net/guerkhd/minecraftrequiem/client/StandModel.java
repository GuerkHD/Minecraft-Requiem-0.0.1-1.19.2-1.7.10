package net.guerkhd.minecraftrequiem.client;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

//SNIPPET:25a
public class StandModel extends HumanoidModel<StandEntity>
{
    public static final ModelLayerLocation BASE = layer("base"), D4C = layer("d4c"),
            KILLER_QUEEN = layer("killer_queen"), MAGICIANS_RED = layer("magicians_red");

    public StandModel(ModelPart root) { super(root); }

    private static ModelLayerLocation layer(String name)
    {
        return new ModelLayerLocation(new ResourceLocation(MinecraftRequiem.MOD_ID, "stand"), name);
    }

    public static LayerDefinition base() { return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0f), 64, 64); }

    /** D4C: zwei lange Ohren. Maße wie in der 1.7.10-Fassung (ModelStand.java). */
    public static LayerDefinition d4c()
    {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        PartDefinition head = mesh.getRoot().getChild("head");
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5f, -14f, -0.5f, 1, 6, 1), PartPose.ZERO);
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(0, 32).addBox(2.5f, -14f, -0.5f, 1, 6, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition killerQueen()
    {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        PartDefinition head = mesh.getRoot().getChild("head");
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(0, 32).addBox(-4, -10, -1, 2, 2, 1), PartPose.ZERO);
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(0, 32).addBox(2, -10, -1, 2, 2, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition magiciansRed()
    {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0f);
        mesh.getRoot().getChild("head").addOrReplaceChild("beak", CubeListBuilder.create().texOffs(0, 32).addBox(-1, -5, -7, 2, 2, 3), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
