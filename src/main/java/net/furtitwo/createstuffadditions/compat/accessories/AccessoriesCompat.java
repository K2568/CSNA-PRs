package net.furtitwo.createstuffadditions.compat.accessories;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.init.CreateSaModItems;
import net.furtitwo.createstuffadditions.item.CuriosJetpackItem;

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
	private static final TagKey<Item> JETPACKS = TagKey.create(Registries.ITEM, new ResourceLocation("create_sa", "jetpack"));

	private AccessoriesCompat() {
	}

	static void init() {
		AccessoriesAPI.registerAccessory(CreateSaModItems.CURIOS_JETPACK.get(), new Accessory() {
			/** Ticked on both sides by Accessories' LivingEntity tick, like Curios' {@code curioTick}. */
			@Override
			public void tick(ItemStack stack, SlotReference reference) {
				if (!(reference.entity() instanceof Player player) || !(stack.getItem() instanceof CuriosJetpackItem jetpack))
					return;
				if (player.getItemBySlot(EquipmentSlot.CHEST).is(JETPACKS)) {
					dropSecondJetpack(reference, player, stack);
					return;
				}
				jetpack.tickInCurioSlot(stack, player);
			}
		});
	}

	/** A jetpack chestplate is already worn: the back jetpack leaves its slot and is tossed like with the drop key. Server side. */
	private static void dropSecondJetpack(SlotReference reference, Player player, ItemStack stack) {
		if (player.level().isClientSide())
			return;
		ItemStack dropped = stack.copy();
		reference.setStack(ItemStack.EMPTY);
		player.drop(dropped, false, true);
		player.displayClientMessage(Component.translatable("message.create_sa.only_one_jetpack"), true);
	}

	static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		AccessoriesCapability capability = AccessoriesCapability.get(entity);
		if (capability == null)
			return ItemStack.EMPTY;
		SlotEntryReference entry = capability.getFirstEquipped(filter);
		return entry == null ? ItemStack.EMPTY : entry.stack();
	}
}
