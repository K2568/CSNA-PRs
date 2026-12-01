package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.ForgeConfigSpec;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;
import net.furtitwo.createstuffadditions.item.CustomFluidHandlerItemStack;

import javax.annotation.Nullable;

/**
 * Fluid tanks of the mod's items (tanks, gadgets, every FuelableItem), attached to each stack.
 * Same capacities as the 1.21 version (config value in display units x 10 = mB).
 */
@Mod.EventBusSubscriber
public class ModCapabilities {
	private static final ResourceLocation ID = new ResourceLocation("create_sa", "fluid_tanks");

	@SubscribeEvent
	public static void attachItemCaps(AttachCapabilitiesEvent<ItemStack> event) {
		ItemStack stack = event.getObject();
		Item item = stack.getItem();
		FuelType type;
		int capacity;
		if (item == CreateSaModItems.SMALL_FILLING_TANK.get() || item == CreateSaModItems.SMALL_FUELING_TANK.get()) {
			capacity = mb(CreateSaConfigConfiguration.SMALLTANKCAPACITY, 800);
			type = item == CreateSaModItems.SMALL_FILLING_TANK.get() ? FuelType.HYDRAULIC : FuelType.HEAT;
		} else if (item == CreateSaModItems.MEDIUM_FILLING_TANK.get() || item == CreateSaModItems.MEDIUM_FUELING_TANK.get()) {
			capacity = mb(CreateSaConfigConfiguration.MEDIUMTANKCAPACITY, 1600);
			type = item == CreateSaModItems.MEDIUM_FILLING_TANK.get() ? FuelType.HYDRAULIC : FuelType.HEAT;
		} else if (item == CreateSaModItems.LARGE_FILLING_TANK.get() || item == CreateSaModItems.LARGE_FUELING_TANK.get()) {
			capacity = mb(CreateSaConfigConfiguration.LARGETANKCAPACITY, 3200);
			type = item == CreateSaModItems.LARGE_FILLING_TANK.get() ? FuelType.HYDRAULIC : FuelType.HEAT;
		} else {
			// Gadgets not yet on the FuelableItem API, then every FuelableItem (jetpacks, exoskeletons, ...)
			if (item == CreateSaModItems.BLOCK_PICKER.get())
				type = FuelType.HYDRAULIC;
			else if (item == CreateSaModItems.GRAPPLIN_WHISK.get() || item == CreateSaModItems.FLAMETHROWER.get())
				type = FuelType.HEAT;
			else if (item == CreateSaModItems.PORTABLE_DRILL.get())
				type = FuelType.STEAM;
			else if (item instanceof FuelableItem fuelable)
				type = fuelable.getFuelType();
			else
				return;
			capacity = mb(CreateSaConfigConfiguration.GADGETCAPACITY, 1600);
		}
		int[] capacities = new int[type.tankCount()];
		java.util.Arrays.fill(capacities, capacity);
		event.addCapability(ID, new Provider(new CustomFluidHandlerItemStack(stack, capacities, type.fluidTags())));
	}

	/** Config value in display units to mB; the default while the config is not loaded yet (stacks made at startup). */
	private static int mb(ForgeConfigSpec.ConfigValue<Double> value, double fallback) {
		double units = CreateSaConfigConfiguration.SPEC.isLoaded() ? value.get() : fallback;
		return (int) Math.round(units) * 10;
	}

	private record Provider(CustomFluidHandlerItemStack handler) implements ICapabilityProvider {
		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
			return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(cap, LazyOptional.of(() -> (IFluidHandlerItem) handler));
		}
	}
}
