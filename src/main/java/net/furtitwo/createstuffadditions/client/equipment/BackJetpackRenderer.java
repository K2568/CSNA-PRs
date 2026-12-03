package net.furtitwo.createstuffadditions.client.equipment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.client.model.Modelcurios_jetpack;
import net.furtitwo.createstuffadditions.fuel.FuelStorage;
import net.furtitwo.createstuffadditions.item.CuriosJetpackItem;

import net.createmod.catnip.animation.AnimationTickHolder;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Back Jetpack model (8 texture frames cycling while flying) plus its propeller and cog partials. Shared by the Accessories
 * and Trinkets renderers, which only adapt their own render signature to {@link #render}.
 */
public final class BackJetpackRenderer {
	private static final int FRAMES = 8;
	private static final ResourceLocation[] TEXTURES = new ResourceLocation[FRAMES];
	/** Baked on first render: the entity models are not baked yet when the slot mods' renderers are registered. */
	private static Modelcurios_jetpack<LivingEntity> model;

	static {
		for (int i = 0; i < FRAMES; i++)
			TEXTURES[i] = new ResourceLocation(CuriosJetpackItem.TEXTURE_PREFIX + (i + 1) + ".png");
	}

	private BackJetpackRenderer() {
	}

	public static void render(ItemStack stack, LivingEntity entity, Object parentModel, PoseStack ms, MultiBufferSource buffer, int light) {
		if (!(parentModel instanceof HumanoidModel<?> humanoid) || !(stack.getItem() instanceof CuriosJetpackItem item))
			return;
		if (model == null)
			model = new Modelcurios_jetpack<>(Minecraft.getInstance().getEntityModels().bakeLayer(Modelcurios_jetpack.LAYER_LOCATION));
		// Follows the body pose (crouching, swimming) by copying the body part, like the Curios renderer did
		model.body.copyFrom(humanoid.body);
		boolean flying = item.hasFuel(stack) && FuelStorage.isFlying(stack);
		int frame = flying ? (int) AnimationTickHolder.getRenderTime(entity.level()) % FRAMES : 0;
		RenderType type = RenderType.armorCutoutNoCull(TEXTURES[frame]);
		model.renderToBuffer(ms, ItemRenderer.getArmorFoilBuffer(buffer, type, false, stack.hasFoil()), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
		FuelableChestplateLayer.renderBack(ms, buffer, light, entity, humanoid, stack, item, ChestplateVisuals::curiosJetpack);
	}
}
