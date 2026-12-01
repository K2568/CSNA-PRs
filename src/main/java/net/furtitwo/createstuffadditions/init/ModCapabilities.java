package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;

import net.minecraftforge.common.ForgeConfigSpec;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.apache.logging.log4j.LogManager;
import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.furtitwo.createstuffadditions.item.CustomFluidHandlerItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * Fluid tanks of the mod's items (tanks, gadgets, every FuelableItem).
 * Same capacities as the 1.21 version (config value in display units x 10 = mB).
 * <p>
 * PORT: the Forge version attached a {@code FLUID_HANDLER_ITEM} capability to each stack
 * ({@code AttachCapabilitiesEvent<ItemStack>}). On Fabric:
 * <ul>
 * <li>the mod reads its tanks with {@link #handler(ItemStack)} (a view over the stack NBT, same keys);</li>
 * <li>other mods (Create spouts / item drains...) get them through {@code FluidStorage.ITEM}, registered by {@link #register()}.</li>
 * </ul>
 */
public final class ModCapabilities {
	private ModCapabilities() {
	}

	/** Tank layout of an item: fuel type and capacity of each tank, in mB. */
	private record Layout(FuelType type, int capacity) {
		int[] capacities() {
			int[] capacities = new int[type.tankCount()];
			Arrays.fill(capacities, capacity);
			return capacities;
		}
	}

	/**
	 * Registers the Fabric Transfer API provider for every item that has tanks.
	 * Call from {@code CreateSaMod.onInitialize()} after {@code CreateSaModItems} is loaded.
	 */
	public static void register() {
		Item[] items = BuiltInRegistries.ITEM.stream().filter(item -> typeOf(item) != null).toArray(Item[]::new);
		if (items.length == 0) {
			LogManager.getLogger(ModCapabilities.class).warn("No fluid tank item found: ModCapabilities.register() called before the items were registered?");
			return;
		}
		FluidStorage.ITEM.registerForItems((stack, context) -> {
			Layout layout = layout(context.getItemVariant().getItem());
			return layout == null ? null : CustomFluidHandlerItemStack.storage(context, layout.capacities(), layout.type().fluidTags());
		}, items);
	}

	/** The tanks of {@code stack}, read and written directly on the stack, or null if the item has none. */
	@Nullable
	public static CustomFluidHandlerItemStack handler(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		Layout layout = layout(stack.getItem());
		return layout == null ? null : new CustomFluidHandlerItemStack(stack, layout.capacities(), layout.type().fluidTags());
	}

	@Nullable
	private static FuelType typeOf(Item item) {
		if (item == CreateSaModItems.SMALL_FILLING_TANK.get() || item == CreateSaModItems.MEDIUM_FILLING_TANK.get() || item == CreateSaModItems.LARGE_FILLING_TANK.get())
			return FuelType.HYDRAULIC;
		if (item == CreateSaModItems.SMALL_FUELING_TANK.get() || item == CreateSaModItems.MEDIUM_FUELING_TANK.get() || item == CreateSaModItems.LARGE_FUELING_TANK.get())
			return FuelType.HEAT;
		// Gadgets not yet on the FuelableItem API, then every FuelableItem (jetpacks, exoskeletons, ...)
		if (item == CreateSaModItems.BLOCK_PICKER.get())
			return FuelType.HYDRAULIC;
		if (item == CreateSaModItems.GRAPPLIN_WHISK.get() || item == CreateSaModItems.FLAMETHROWER.get())
			return FuelType.HEAT;
		if (item == CreateSaModItems.PORTABLE_DRILL.get())
			return FuelType.STEAM;
		if (item instanceof FuelableItem fuelable)
			return fuelable.getFuelType();
		return null;
	}

	@Nullable
	private static Layout layout(Item item) {
		FuelType type = typeOf(item);
		if (type == null)
			return null;
		int capacity;
		if (item == CreateSaModItems.SMALL_FILLING_TANK.get() || item == CreateSaModItems.SMALL_FUELING_TANK.get())
			capacity = mb(CreateSaConfigConfiguration.SMALLTANKCAPACITY, 800);
		else if (item == CreateSaModItems.MEDIUM_FILLING_TANK.get() || item == CreateSaModItems.MEDIUM_FUELING_TANK.get())
			capacity = mb(CreateSaConfigConfiguration.MEDIUMTANKCAPACITY, 1600);
		else if (item == CreateSaModItems.LARGE_FILLING_TANK.get() || item == CreateSaModItems.LARGE_FUELING_TANK.get())
			capacity = mb(CreateSaConfigConfiguration.LARGETANKCAPACITY, 3200);
		else
			capacity = mb(CreateSaConfigConfiguration.GADGETCAPACITY, 1600);
		return new Layout(type, capacity);
	}

	/** Config value in display units to mB; the default while the config is not loaded yet (stacks made at startup). */
	private static int mb(ForgeConfigSpec.ConfigValue<Double> value, double fallback) {
		double units = CreateSaConfigConfiguration.SPEC.isLoaded() ? value.get() : fallback;
		return (int) Math.round(units) * 10;
	}
}
