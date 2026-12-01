package net.furtitwo.createstuffadditions.mixins.client;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;

import net.furtitwo.createstuffadditions.events.ClientEvents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * PORT: Forge's {@code RenderArmEvent} (fired by ItemInHandRenderer right before these calls, cancelling skips them) has no Fabric
 * API equivalent. The chestplate arm replaces the vanilla first-person arm here.
 * Small difference: vanilla also calls these methods for the hands holding a map, where Forge 1.20.1 did not fire the event,
 * so the chestplate arm now also shows when holding a map.
 */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererArmMixin {
	@Inject(method = "renderRightHand", at = @At("HEAD"), cancellable = true)
	private void create_sa$renderRightHand(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, CallbackInfo ci) {
		if (ClientEvents.renderFirstPersonArm(poseStack, buffer, packedLight, player, HumanoidArm.RIGHT))
			ci.cancel();
	}

	@Inject(method = "renderLeftHand", at = @At("HEAD"), cancellable = true)
	private void create_sa$renderLeftHand(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player, CallbackInfo ci) {
		if (ClientEvents.renderFirstPersonArm(poseStack, buffer, packedLight, player, HumanoidArm.LEFT))
			ci.cancel();
	}
}
