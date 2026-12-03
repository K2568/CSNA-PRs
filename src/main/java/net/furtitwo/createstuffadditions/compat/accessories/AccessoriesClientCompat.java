package net.furtitwo.createstuffadditions.compat.accessories;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.client.equipment.BackJetpackRenderer;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;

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

	private static final class JetpackRenderer implements AccessoryRenderer {
		@Override
		public <M extends LivingEntity> void render(ItemStack stack, SlotReference reference, PoseStack ms, EntityModel<M> parentModel, MultiBufferSource buffer, int light,
				float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			BackJetpackRenderer.render(stack, reference.entity(), parentModel, ms, buffer, light);
		}
	}
}
