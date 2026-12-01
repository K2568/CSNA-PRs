package net.furtitwo.createstuffadditions.fuel;

import net.furtitwo.createstuffadditions.util.StackData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;

import net.furtitwo.createstuffadditions.init.ModCapabilities;
import net.furtitwo.createstuffadditions.item.CustomFluidHandlerItemStack;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;

import org.jetbrains.annotations.Nullable;

/**
 * Single entry point to read and change the fluids stored in a fuelable item, in the spirit of Create's {@code BacktankUtil}.
 * Amounts are in mB. "Display units" (what tooltips show and what the config calls capacity) are mB / 10.
 * PORT: on Fabric the tanks are read straight from the stack NBT through {@link CustomFluidHandlerItemStack}
 * (same keys as the Forge version); other mods see them through {@code FluidStorage.ITEM} (see {@link ModCapabilities}).
 */
public final class FuelStorage {
	public static final int MB_PER_UNIT = 10;
	private static final String LEGACY_FUEL = "tagFuel";
	private static final String LEGACY_WATER = "tagWater";
	private static final String FLYING = "isFlying";

	private FuelStorage() {
	}

	@Nullable
	public static CustomFluidHandlerItemStack handler(ItemStack stack) {
		return ModCapabilities.handler(stack);
	}

	public static int amount(ItemStack stack, int tank) {
		CustomFluidHandlerItemStack handler = handler(stack);
		return handler == null || tank >= handler.getTanks() ? 0 : handler.getFluidInTank(tank).getAmount();
	}

	public static int amount(ItemStack stack, FuelType type, FuelType.Resource resource) {
		int index = type.indexOf(resource);
		return index < 0 ? 0 : amount(stack, index);
	}

	/** True when every tank the type needs holds some fluid (steam needs both lava and water). */
	public static boolean hasFuel(ItemStack stack, FuelType type) {
		CustomFluidHandlerItemStack handler = handler(stack);
		if (handler == null)
			return false;
		for (int i = 0; i < type.tankCount(); i++)
			if (handler.getFluidInTank(i).getAmount() <= 0)
				return false;
		return true;
	}

	/** Average fill ratio (0..1) of the item's tanks, against the synced display capacity. */
	public static float fillRatio(ItemStack stack, FuelType type, double displayCapacity) {
		if (displayCapacity <= 0)
			return 0;
		float sum = 0;
		for (int i = 0; i < type.tankCount(); i++)
			sum += Math.min(1f, amount(stack, i) / (float) (displayCapacity * MB_PER_UNIT));
		return sum / type.tankCount();
	}

	/** Drains {@code mbPerTank} from every tank the type uses. */
	public static void consume(ItemStack stack, FuelType type, int mbPerTank) {
		CustomFluidHandlerItemStack handler = handler(stack);
		if (handler == null)
			return;
		for (int i = 0; i < type.tankCount(); i++)
			handler.drain(type.tank(i).fluid, mbPerTank, false);
	}

	/** Fills the tank matching {@code resource}; returns the amount accepted in mB. */
	public static int fill(ItemStack stack, FuelType.Resource resource, int mb, boolean simulate) {
		CustomFluidHandlerItemStack handler = handler(stack);
		if (handler == null || mb <= 0)
			return 0;
		return handler.fill(resource.fluid, mb, simulate);
	}

	public static int space(ItemStack stack, FuelType type, FuelType.Resource resource) {
		CustomFluidHandlerItemStack handler = handler(stack);
		int index = type.indexOf(resource);
		if (handler == null || index < 0)
			return 0;
		return handler.getTankCapacity(index) - handler.getFluidInTank(index).getAmount();
	}

	public static double gadgetCapacity(@Nullable LevelAccessor level) {
		return level != null ? CreateSaModVariables.MapVariables.get(level).gadgetCapacity : 1600;
	}

	// ---- transient flags stored on the stack (written only when they change) ----

	public static boolean isFlying(ItemStack stack) {
		CompoundTag data = stack.getTag();
		return data != null && data.getBoolean(FLYING);
	}

	public static void setFlying(ItemStack stack, boolean flying) {
		if (isFlying(stack) != flying)
			StackData.update(stack, tag -> tag.putBoolean(FLYING, flying));
	}

	/**
	 * Older versions stored right-click refuels in "tagFuel"/"tagWater" (display units) that nothing else read.
	 * Moves those values into the real tanks once, then removes the keys.
	 */
	public static void migrateLegacy(ItemStack stack, FuelType type) {
		CompoundTag tag = stack.getTag();
		if (tag == null || !(tag.contains(LEGACY_FUEL) || tag.contains(LEGACY_WATER)))
			return;
		double fuel = tag.getDouble(LEGACY_FUEL);
		double water = tag.getDouble(LEGACY_WATER);
		StackData.update(stack, t -> {
			t.remove(LEGACY_FUEL);
			t.remove(LEGACY_WATER);
		});
		if (fuel > 0 && type.uses(FuelType.Resource.LAVA))
			fill(stack, FuelType.Resource.LAVA, (int) Math.round(fuel * MB_PER_UNIT), false);
		if (water > 0 && type.uses(FuelType.Resource.WATER))
			fill(stack, FuelType.Resource.WATER, (int) Math.round(water * MB_PER_UNIT), false);
	}
}
