package dev.parapet.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Geometry exported from art/macaw_heavy.bbmodel.
final class MacawHeavyModel {
    private MacawHeavyModel() {}

    static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition bird = root.addOrReplaceChild("bird", CubeListBuilder.create(),
            PartPose.offset(0.0F, 24.0F, 0.0F));

        bird.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 130).addBox(-5.0F, 1.48F, -4.25F, 10.0F, 6.0F, 10.0F)
                .texOffs(52, 130).addBox(-6.0F, -5.6F, -6.17F, 12.0F, 9.0F, 13.0F)
                .texOffs(0, 165).addBox(-5.5F, -9.08F, -5.21F, 11.0F, 5.0F, 11.0F, new CubeDeformation(-0.09F))
                .texOffs(52, 165).addBox(-4.0F, -2.45F, -6.67F, 8.0F, 5.0F, 2.0F),
            PartPose.offsetAndRotation(0.0F, -11.43F, 0.75F, 0.5236F, 0.0F, 0.0F));

        bird.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-5.5F, -8.03F, -5.6F, 11.0F, 11.0F, 10.0F)
                .texOffs(74, 22).addBox(-5.0F, -8.9F, -5.11F, 10.0F, 1.0F, 9.0F)
                .texOffs(0, 37).addBox(-3.5F, -4.505F, -8.9F, 7.0F, 5.0F, 4.0F)
                .texOffs(31, 37).addBox(-3.0F, -0.755F, -9.7F, 6.0F, 4.0F, 5.0F)
                .texOffs(55, 37).addBox(-2.5F, 0.135F, -10.84F, 5.0F, 2.0F, 2.0F)
                .texOffs(72, 37).addBox(-3.0F, -5.405F, -6.39F, 6.0F, 1.0F, 1.0F)
                .texOffs(99, 218).addBox(-3.0F, -3.315F, -10.9F, 6.0F, 4.0F, 3.0F)
                .texOffs(0, 233).addBox(-2.5F, -5.115F, -8.62F, 5.0F, 1.0F, 3.0F)
                .texOffs(17, 233).addBox(-2.0F, 1.915F, -10.72F, 4.0F, 1.0F, 1.0F),
            PartPose.offset(0.0F, -19.33F, -3.1F));

        bird.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-4.5F, -1.18F, -0.5F, 9.0F, 2.0F, 16.0F)
                .texOffs(52, 82).addBox(-3.0F, -1.31F, 14.85F, 6.0F, 2.0F, 20.0F)
                .texOffs(0, 110).addBox(-1.0F, -0.44F, 34.2F, 2.0F, 1.0F, 10.0F)
                .texOffs(38, 218).addBox(-3.5F, -1.48F, 0.05F, 7.0F, 1.0F, 10.0F),
            PartPose.offsetAndRotation(0.0F, -8.2F, 5.52F, -0.1222F, 0.0F, 0.0F));

        bird.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 52).addBox(0.0F, -0.67F, -4.02F, 2.0F, 15.0F, 10.0F)
                .texOffs(68, 52).addBox(-0.09F, 12.71F, -1.16F, 1.0F, 9.0F, 7.0F)
                .texOffs(0, 200).addBox(1.37F, -0.9F, -3.54F, 1.0F, 7.0F, 8.0F)
                .texOffs(70, 200).addBox(0.24F, 11.67F, 0.29F, 1.0F, 8.0F, 6.0F)
                .texOffs(0, 218).addBox(1.22F, 5.48F, -2.65F, 1.0F, 6.0F, 8.0F)
                .texOffs(73, 218).addBox(0.005F, 20.81F, 0.58F, 1.0F, 4.0F, 5.0F),
            PartPose.offsetAndRotation(5.87F, -19.08F, 0.12F, 0.7854F, 0.0F, 0.0F));

        bird.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(112, 52).addBox(-1.5F, -3.3F, -1.24F, 3.0F, 4.0F, 3.0F)
                .texOffs(112, 67).addBox(-1.0F, -0.27F, -0.85F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.07F))
                .texOffs(108, 82).addBox(-1.0125F, 3.461F, -1.184F, 2.025F, 0.729F, 2.0925F)
                .texOffs(108, 82).addBox(0.027F, 3.824F, -3.3845F, 0.6345F, 0.486F, 2.7675F)
                .texOffs(108, 82).addBox(-0.918F, 3.8175F, -2.8985F, 0.648F, 0.4725F, 2.43F)
                .texOffs(108, 82).addBox(0.027F, 3.8145F, -0.01F, 0.594F, 0.4455F, 1.917F)
                .texOffs(108, 82).addBox(-0.8775F, 3.8075F, 0.1F, 0.6075F, 0.4725F, 1.593F),
            PartPose.offset(2.94F, -4.35F, 0.32F));

        bird.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(33, 52).addBox(-2.0F, -0.67F, -4.02F, 2.0F, 15.0F, 10.0F)
                .texOffs(88, 52).addBox(-0.91F, 12.71F, -1.16F, 1.0F, 9.0F, 7.0F)
                .texOffs(33, 200).addBox(-2.37F, -0.9F, -3.54F, 1.0F, 7.0F, 8.0F)
                .texOffs(96, 200).addBox(-1.24F, 11.67F, 0.29F, 1.0F, 8.0F, 6.0F)
                .texOffs(19, 218).addBox(-2.22F, 5.48F, -2.65F, 1.0F, 6.0F, 8.0F)
                .texOffs(86, 218).addBox(-1.005F, 20.81F, 0.58F, 1.0F, 4.0F, 5.0F),
            PartPose.offsetAndRotation(-5.87F, -19.08F, 0.12F, 0.7854F, 0.0F, 0.0F));

        bird.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(112, 52).addBox(-1.5F, -3.3F, -1.24F, 3.0F, 4.0F, 3.0F)
                .texOffs(112, 67).addBox(-1.0F, -0.27F, -0.85F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.07F))
                .texOffs(108, 82).addBox(-1.0125F, 3.461F, -1.184F, 2.025F, 0.729F, 2.0925F)
                .texOffs(108, 82).addBox(0.027F, 3.824F, -3.3845F, 0.6345F, 0.486F, 2.7675F)
                .texOffs(108, 82).addBox(-0.918F, 3.8175F, -2.8985F, 0.648F, 0.4725F, 2.43F)
                .texOffs(108, 82).addBox(0.027F, 3.8145F, -0.01F, 0.594F, 0.4455F, 1.917F)
                .texOffs(108, 82).addBox(-0.8775F, 3.8075F, 0.1F, 0.6075F, 0.4725F, 1.593F),
            PartPose.offset(-2.94F, -4.35F, 0.32F));

        return LayerDefinition.create(mesh, 128, 256);
    }
}
