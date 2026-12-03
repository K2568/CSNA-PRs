package net.furtitwo.createstuffadditions.compat.accessories;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.compat.BackSlot;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import io.wispforest.accessories.api.slot.SlotReference;

import java.util.function.Predicate;

/**
 * Accessories API calls. Only loaded when Accessories is present (see {@link Accessories}).
 * The jetpack goes in the "back" slot through the item tag {@code data/accessories/tags/items/back.json} (was {@code curios:back}).
 */
final class AccessoriesCompat {
	private AccessoriesCompat() {
	}

	static void init() {
		AccessoriesAPI.registerAccessory(CreateSaModItems.CURIOS_JETPACK.get(), new Accessory() {
			/** Ticked on both sides by Accessories' LivingEntity tick. */
			@Override
			public void tick(ItemStack stack, SlotReference reference) {
				BackSlot.tickJetpack(stack, reference.entity(), () -> reference.setStack(ItemStack.EMPTY));
			}
		});
	}

	static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		AccessoriesCapability capability = AccessoriesCapability.get(entity);
		if (capability == null)
			return ItemStack.EMPTY;
		SlotEntryReference entry = capability.getFirstEquipped(filter);
		return entry == null ? ItemStack.EMPTY : entry.stack();
	}
}
