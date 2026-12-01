package net.furtitwo.createstuffadditions.events;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;

import net.furtitwo.createstuffadditions.client.equipment.ArmorModelCache;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateArmorModel;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisual;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisuals;
import net.furtitwo.createstuffadditions.client.equipment.FuelableChestplateLayer;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Client rendering hooks of the powered chestplates.
 * PORT: the Forge subscribers are replaced by:
 * <ul>
 *     <li>{@code EntityRenderersEvent.AddLayers} -> {@link FuelableChestplateLayer#register()} (Fabric feature renderer callback);</li>
 *     <li>{@code IClientItemExtensions#getHumanoidArmorModel} -> {@link ChestplateArmorModel#register()} (Fabric ArmorRenderer);</li>
 *     <li>{@code RegisterItemDecorationsEvent} -> {@code mixins.client.GuiGraphicsItemDecorationsMixin};</li>
 *     <li>{@code RenderArmEvent} -> {@code mixins.client.PlayerRendererArmMixin}, which calls {@link #renderFirstPersonArm}.
 *     The arm is now picked from the rendered player's chest slot, so the client tick cache ({@code ClientTickEvent}) is gone.</li>
 * </ul>
 */
public final class ClientEvents {
	private ClientEvents() {
	}

	/** Client init, after item registration. */
	public static void register() {
		FuelableChestplateLayer.register();
		ChestplateArmorModel.register();
	}

	/**
	 * Draws the chestplate's own arm instead of the vanilla first-person arm.
	 *
	 * @return true when the vanilla arm must not be rendered (the Forge event was cancelled)
	 */
	public static boolean renderFirstPersonArm(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, HumanoidArm side) {
		Item item = player.getItemBySlot(EquipmentSlot.CHEST).getItem();
		ChestplateVisual visual = ChestplateVisuals.get(item);
		if (visual == null || visual.firstPerson() == null)
			return false;
		ChestplateVisual.FirstPerson spec = visual.firstPerson();
		ChestplateVisual.Parts parts = ArmorModelCache.firstPerson(item, spec);
		ModelPart arm = side == HumanoidArm.LEFT ? parts.leftArm() : parts.rightArm();
		arm.xRot = 0;
		arm.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(spec.texture())), packedLight, OverlayTexture.NO_OVERLAY);
		return true;
	}
}
