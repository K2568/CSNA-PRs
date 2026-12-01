package net.furtitwo.createstuffadditions.mixins.fuel;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.logic.tank.TossRefuelling;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * PORT: replaces Forge's {@code ItemTossEvent}. Forge fires it from {@code Player#drop(ItemStack, boolean)} (items
 * thrown out of a container, given back to a full inventory...); a canceled event makes the method return null.
 * The 3-argument {@code drop} is not hooked: it is also used for death drops.
 */
@Mixin(Player.class)
public abstract class PlayerTossMixin {
	@Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"), cancellable = true)
	private void create_sa$tossRefuel(ItemStack stack, boolean includeThrowerName, CallbackInfoReturnable<ItemEntity> cir) {
		if (TossRefuelling.onItemToss((Player) (Object) this, stack))
			cir.setReturnValue(null);
	}
}
