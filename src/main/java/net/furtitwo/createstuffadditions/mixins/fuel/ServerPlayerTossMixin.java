package net.furtitwo.createstuffadditions.mixins.fuel;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.logic.tank.TossRefuelling;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * PORT: replaces Forge's {@code ItemTossEvent} for the drop key (Q / CTRL+Q). Forge patches
 * {@code ServerPlayer#drop(boolean)} to go through {@code ForgeHooks.onPlayerTossEvent}; here the inner
 * {@code drop(ItemStack, boolean, boolean)} call is skipped when the stack refuelled the off-hand item.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerTossMixin {
	@WrapOperation(method = "drop(Z)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;"))
	private ItemEntity create_sa$tossRefuel(ServerPlayer self, ItemStack stack, boolean dropAround, boolean includeThrowerName, Operation<ItemEntity> original) {
		if (TossRefuelling.onItemToss(self, stack))
			return null;
		return original.call(self, stack, dropAround, includeThrowerName);
	}
}
