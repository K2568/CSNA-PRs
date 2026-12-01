package net.furtitwo.createstuffadditions.fuel;

import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import org.jetbrains.annotations.Nullable;

/**
 * Converts items (buckets, potions, sponges, burnables) into stored fluid. Shared by the inventory right-click
 * ({@link #insert}, whole stack while CTRL is held) and by tossing items ({@code TossRefuelling}).
 */
public final class FuelRefuel {
	private FuelRefuel() {
	}

	/**
	 * What one item of a stack gives.
	 *
	 * @param valueMb   fluid given by one item, in mB
	 * @param remainder container handed back for one item (bucket, bottle, sponge), or empty
	 */
	public record Source(FuelType.Resource resource, int valueMb, ItemStack remainder, SoundEvent sound) {
	}

	/**
	 * mB of lava-equivalent fuel one item gives: 10 mB per 200 ticks of burn time.
	 * Uses {@link ForgeHooks#getBurnTime}: on Forge 1.20.1 {@code ItemStack#getBurnTime} only asks the item's own
	 * override and returns -1 for every vanilla fuel (coal, lava bucket...).
	 */
	public static int burnValueMb(ItemStack stack) {
		int burnTime = ForgeHooks.getBurnTime(stack, null);
		return burnTime <= 0 ? 0 : (int) Math.round(burnTime * 0.005) * FuelStorage.MB_PER_UNIT;
	}

	/** mB of water one item gives, or 0. */
	public static int waterValueMb(ItemStack stack) {
		if (stack.is(Items.WATER_BUCKET))
			return 1000;
		if (stack.is(Items.WET_SPONGE))
			return 500;
		if (stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER)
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

	/** What {@code stack} gives to a target accepting water and/or fuel (water is tried first), or null if nothing. */
	@Nullable
	public static Source sourceOf(ItemStack stack, boolean acceptsWater, boolean acceptsFuel) {
		if (stack.isEmpty())
			return null;
		int water = waterValueMb(stack);
		if (acceptsWater && water > 0)
			return new Source(FuelType.Resource.WATER, water, waterRemainder(stack), SoundEvents.BUCKET_EMPTY);
		int fuel = burnValueMb(stack);
		if (acceptsFuel && fuel > 0)
			return new Source(FuelType.Resource.LAVA, fuel, stack.getCraftingRemainingItem(), SoundEvents.FIRE_EXTINGUISH);
		return null;
	}

	/** Free space, in mB, of the tank of {@code target} that accepts {@code resource} (0 if none). */
	public static int space(ItemStack target, FuelType.Resource resource) {
		IFluidHandlerItem handler = FuelStorage.handler(target);
		if (handler == null)
			return 0;
		FluidStack probe = new FluidStack(resource.fluid, 1);
		for (int tank = 0; tank < handler.getTanks(); tank++)
			if (handler.isFluidValid(tank, probe))
				return handler.getTankCapacity(tank) - handler.getFluidInTank(tank).getAmount();
		return 0;
	}

	/**
	 * How many of {@code available} items to use: one, or with {@code all} enough to fill the free space
	 * (the last one may overflow, like a single item does). 0 when the tank is full.
	 */
	public static int itemsToUse(ItemStack target, Source source, int available, boolean all) {
		int space = space(target, source.resource());
		if (space <= 0 || available <= 0)
			return 0;
		return all ? Math.min(available, (space + source.valueMb() - 1) / source.valueMb()) : 1;
	}

	/** Pours {@code count} items into {@code target}; returns the containers to hand back (empty if none). */
	public static ItemStack pour(ItemStack target, Source source, int count) {
		FuelStorage.fill(target, source.resource(), source.valueMb() * count, false);
		if (source.remainder().isEmpty())
			return ItemStack.EMPTY;
		ItemStack given = source.remainder().copy();
		given.setCount(count);
		return given;
	}

	/**
	 * Right-click of the cursor stack onto {@code target} in an inventory: one item, or with {@code all} (CTRL held)
	 * as many as the tank can take. Returns false (letting vanilla swap the stacks) when nothing was inserted.
	 */
	public static boolean insert(ItemStack target, FuelType type, ItemStack source, Player player, SlotAccess access, boolean all) {
		Source what = sourceOf(source, type.uses(FuelType.Resource.WATER), type.uses(FuelType.Resource.LAVA));
		if (what == null)
			return false;
		int count = itemsToUse(target, what, source.getCount(), all);
		if (count <= 0)
			return false;
		ItemStack containers = pour(target, what, count);
		boolean emptied = source.getCount() == count;
		source.shrink(count);
		if (!containers.isEmpty()) {
			if (emptied && count <= containers.getMaxStackSize())
				access.set(containers);
			else
				ItemHandlerHelper.giveItemToPlayer(player, containers);
		}
		player.playSound(what.sound(), 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.1f);
		return true;
	}
}
