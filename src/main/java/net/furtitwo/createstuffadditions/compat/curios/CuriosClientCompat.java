package net.furtitwo.createstuffadditions.compat.curios;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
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

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

import com.mojang.blaze3d.vertex.PoseStack;

/** Client half of the Curios compat. Only loaded on the client when Curios is present. */
final class CuriosClientCompat {
	private CuriosClientCompat() {
	}

	static void registerRenderers() {
		CuriosRendererRegistry.register(CreateSaModItems.CURIOS_JETPACK.get(), JetpackRenderer::new);
	}

	/** Back jetpack model (8 texture frames cycling while flying) plus its propeller and cog partials. */
	private static final class JetpackRenderer implements ICurioRenderer {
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
		public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext, PoseStack ms, RenderLayerParent<T, M> parent, MultiBufferSource buffer, int light,
				float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			if (!(parent.getModel() instanceof HumanoidModel<?> humanoid) || !(stack.getItem() instanceof CuriosJetpackItem item))
				return;
			// Follows the body pose (crouching, swimming) instead of the old translate/rotateIfSneaking
			model.body.copyFrom(humanoid.body);
			boolean flying = item.hasFuel(stack) && FuelStorage.isFlying(stack);
			int frame = flying ? (int) AnimationTickHolder.getRenderTime(slotContext.entity().level()) % FRAMES : 0;
			RenderType type = RenderType.armorCutoutNoCull(TEXTURES[frame]);
			model.renderToBuffer(ms, ItemRenderer.getArmorFoilBuffer(buffer, type, false, stack.hasFoil()), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
			FuelableChestplateLayer.renderBack(ms, buffer, light, slotContext.entity(), humanoid, stack, item, ChestplateVisuals::curiosJetpack);
		}
	}
}
