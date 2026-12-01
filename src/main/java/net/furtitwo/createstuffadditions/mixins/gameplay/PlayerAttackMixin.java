package net.furtitwo.createstuffadditions.mixins.gameplay;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.furtitwo.createstuffadditions.logic.armor.ExoskeletonPunch;

/**
 * PORT: replaces Forge's CriticalHitEvent (fired inside Player.attack, inside {@code if (damage > 0 || bonus > 0)}).
 * Injected right before {@code Vec3 vec3 = target.getDeltaMovement()} (first Entity.getDeltaMovement call of
 * Player.attack in 1.20.1), so the push is part of the velocity vanilla saves and restores around the hurt call, as on Forge.
 */
@Mixin(Player.class)
public abstract class PlayerAttackMixin {
	@Inject(method = "attack(Lnet/minecraft/world/entity/Entity;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;", ordinal = 0))
	private void create_sa$exoskeletonPunch(Entity target, CallbackInfo ci) {
		ExoskeletonPunch.onPlayerAttack((Player) (Object) this, target);
	}
}
