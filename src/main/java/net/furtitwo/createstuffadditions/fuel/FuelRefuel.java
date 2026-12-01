package net.furtitwo.createstuffadditions.fuel;

import net.neoforged.neoforge.items.ItemHandlerHelper;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/** Converts items (buckets, potions, sponges, burnables) into stored fluid. */
public final class FuelRefuel {
	private FuelRefuel() {
	}

	/** mB of lava-equivalent fuel one item gives: 10 mB per 200 ticks of burn time, as before. */
	public static int burnValueMb(ItemStack stack) {
		int burnTime = stack.getBurnTime(null);
		return burnTime <= 0 ? 0 : (int) Math.round(burnTime * 0.005) * FuelStorage.MB_PER_UNIT;
	}

	/** mB of water one item gives, or 0. */
	public static int waterValueMb(ItemStack stack) {
		if (stack.is(Items.WATER_BUCKET))
			return 1000;
		if (stack.is(Items.WET_SPONGE))
			return 500;
		if (stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER))
			return 250;
		return 0;
	}

	public static ItemStack waterRemainder(ItemStack stack) {
		if (stack.is(Items.WATER_BUCKET))
			return new ItemStack(Items.BUCKET);
		if (stack.is(Items.WET_SPONGE))
			return new ItemStack(Items.SPONGE);
		if (stack.is(Items.POTION))
			return new ItemStack(Items.GLASS_BOTTLE);
		return ItemStack.EMPTY;
	}

	/**
	 * Consumes source items into the matching tank of {@code target}: one item, or with {@code all} as many items of the
	 * stack as the tank can take (holding CTRL). Container remainders (buckets, bottles, sponges) are given back.
	 * Returns false (letting vanilla swap the stacks) when the source is not usable or the tank is full.
	 */
	public static boolean insert(ItemStack target, FuelType type, ItemStack source, Player player, SlotAccess access, boolean all) {
		if (source.isEmpty())
			return false;
		FuelType.Resource resource;
		int value;
		ItemStack remainder;
		SoundEvent sound;
		int water = waterValueMb(source);
		if (water > 0 && type.uses(FuelType.Resource.WATER)) {
			resource = FuelType.Resource.WATER;
			value = water;
			remainder = waterRemainder(source);
			sound = SoundEvents.BUCKET_EMPTY;
		} else if (type.uses(FuelType.Resource.LAVA) && (value = burnValueMb(source)) > 0) {
			resource = FuelType.Resource.LAVA;
			remainder = source.getCraftingRemainingItem();
			sound = SoundEvents.FIRE_EXTINGUISH;
		} else {
			return false;
		}
		int space = FuelStorage.space(target, type, resource);
		if (space <= 0)
			return false;
		// Items needed to fill the free space (the last one may overflow, like a single insert does)
		int count = all ? Math.min(source.getCount(), (space + value - 1) / value) : 1;
		FuelStorage.fill(target, resource, value * count, false);
		boolean emptied = source.getCount() == count;
		source.shrink(count);
		if (!remainder.isEmpty()) {
			ItemStack given = remainder.copyWithCount(count);
			if (emptied && count <= given.getMaxStackSize())
				access.set(given);
			else
				ItemHandlerHelper.giveItemToPlayer(player, given);
		}
		player.playSound(sound, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.1f);
		return true;
	}
}
