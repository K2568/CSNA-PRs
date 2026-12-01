package net.furtitwo.createstuffadditions.client.model;

import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.EntityModel;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

// Back Jetpack (Accessories "back" slot on Fabric, was the Curios back slot on Forge; class name kept to limit the diff), ported from the old curios_jetpack MCreator workspace. Made with Blockbench 4.6.4
public class Modelcurios_jetpack<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("create_sa", "modelcurios_jetpack"), "main");
	public final ModelPart body;

	public Modelcurios_jetpack(ModelPart root) {
		this.body = root.getChild("body");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.501F)).mirror(false).texOffs(48, 0).addBox(1.0F, 1.5F, 4.05F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.5F))
						.texOffs(48, 0).addBox(-5.0F, 1.5F, 4.05F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.5F)).texOffs(0, 0).addBox(-2.0F, 2.5F, 3.05F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.5F)).texOffs(45, 12).mirror()
						.addBox(-5.0F, 9.35F, 4.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.25F)).mirror(false).texOffs(45, 12).mirror().addBox(1.0F, 9.35F, 4.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.25F)).mirror(false),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		body.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 53).addBox(-0.7F, 0.5F, -4.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.075F)), PartPose.offsetAndRotation(0.0F, -2.75F, 5.75F, 0.0F, -1.5708F, 0.0F));
		// Propellers (top) and cogwheel (back) are Flywheel partials: ANDESITE_JETPACK_PROPELLER / BRASS_COG, see ChestplateVisuals#curiosJetpack
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}
}
