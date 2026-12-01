package net.furtitwo.createstuffadditions.compat.accessories;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisuals;
import net.furtitwo.createstuffadditions.client.equipment.FuelableChestplateLayer;
import net.furtitwo.createstuffadditions.client.model.Modelcurios_jetpack;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;
import net.furtitwo.createstuffadditions.item.CuriosJetpackItem;

import net.createmod.catnip.animation.AnimationTickHolder;

import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotReference;

import com.mojang.blaze3d.vertex.PoseStack;

/** Client half of the Accessories compat. Only loaded on the client when Accessories is present. */
final class AccessoriesClientCompat {
	private AccessoriesClientCompat() {
	}

	static void registerRenderers() {
		AccessoriesRendererRegistry.registerRenderer(CreateSaModItems.CURIOS_JETPACK.get(), JetpackRenderer::new);
	}

	/** Back jetpack model (8 texture frames cycling while flying) plus its propeller and cog partials. */
	private static final class JetpackRenderer implements AccessoryRenderer {
		private static final int FRAMES = 8;
		private static final ResourceLocation[] TEXTURES = new ResourceLocation[FRAMES];

		static {
			for (int i = 0; i < FRAMES; i++)
				TEXTURES[i] = new ResourceLocation(CuriosJetpackItem.TEXTURE_PREFIX + (i + 1) + ".png");
		}

		private final Modelcurios_jetpack<LivingEntity> model;

		JetpackRenderer() {
			model = new Modelcurios_jetpack<>(Minecraft.getInstance().getEntityModels().bakeLayer(Modelcurios_jetpack.LAYER_LOCATION));
		}

		@Override
		public <M extends LivingEntity> void render(ItemStack stack, SlotReference reference, PoseStack ms, EntityModel<M> parentModel, MultiBufferSource buffer, int light,
				float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			if (!(parentModel instanceof HumanoidModel<?> humanoid) || !(stack.getItem() instanceof CuriosJetpackItem item))
				return;
			LivingEntity entity = reference.entity();
			// Follows the body pose (crouching, swimming) by copying the body part, like the Curios renderer did
			// (equivalent to AccessoryRenderer.followBodyRotations + translateToChest for this full-body model)
			model.body.copyFrom(humanoid.body);
			boolean flying = item.hasFuel(stack) && FuelStorage.isFlying(stack);
			int frame = flying ? (int) AnimationTickHolder.getRenderTime(entity.level()) % FRAMES : 0;
			RenderType type = RenderType.armorCutoutNoCull(TEXTURES[frame]);
			model.renderToBuffer(ms, ItemRenderer.getArmorFoilBuffer(buffer, type, false, stack.hasFoil()), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
			FuelableChestplateLayer.renderBack(ms, buffer, light, entity, humanoid, stack, item, ChestplateVisuals::curiosJetpack);
		}
	}
}
