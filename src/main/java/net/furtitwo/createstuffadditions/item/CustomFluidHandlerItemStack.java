package net.furtitwo.createstuffadditions.item;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantItemStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import net.furtitwo.createstuffadditions.fuel.TankFluid;
import net.furtitwo.createstuffadditions.util.StackData;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The fluid tanks of one of the mod's item stacks, stored in the stack's NBT as {@code Fluid<i>} (fluid id) and
 * {@code Amount<i>} (mB), the same keys as the Forge version so existing worlds keep their content.
 * <p>
 * PORT: was a Forge {@code IFluidHandlerItem} attached through {@code AttachCapabilitiesEvent}. On Fabric the mod
 * uses this class directly on the live stack (amounts in mB, {@link TankFluid} instead of {@code FluidStack},
 * {@code boolean simulate} instead of {@code FluidAction}), and other mods (Create spouts, item drains...) see the
 * same tanks through Fabric's {@code FluidStorage.ITEM}, built by {@link #storage} (amounts in droplets, 81 per mB,
 * only whole mB are moved).
 */
public class CustomFluidHandlerItemStack {
	private static final String TAG_FLUID = "Fluid";
	private static final String TAG_AMOUNT = "Amount";
	/** Droplets per mB on Fabric (81000 per bucket). */
	public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;

	private final ItemStack container;
	private final int[] capacities;
	private final TagKey<Fluid>[] fluidTags;

	// Single tank constructor
	@SuppressWarnings("unchecked")
	public CustomFluidHandlerItemStack(ItemStack container, int capacity, TagKey<Fluid> fluidTag) {
		this(container, new int[]{capacity}, new TagKey[]{fluidTag});
	}

	// Multi tank constructor
	public CustomFluidHandlerItemStack(ItemStack container, int[] capacities, TagKey<Fluid>[] fluidTags) {
		this.container = container;
		this.capacities = capacities;
		this.fluidTags = fluidTags;
		if (capacities.length != fluidTags.length) {
			throw new IllegalArgumentException("capacities and fluidTags length mismatch");
		}
	}

	// ---- static helpers (no FluidStack on Fabric: fluid + amount in mB) ----

	@Nullable
	private static CustomFluidHandlerItemStack handlerOf(@Nullable ItemStack stack) {
		// Loaded lazily to avoid a class-init cycle with ModCapabilities.
		return stack == null ? null : net.furtitwo.createstuffadditions.fuel.FuelStorage.handler(stack);
	}

	public static int fillTank(ItemStack stack, Fluid fluid, int mb, boolean simulate) {
		CustomFluidHandlerItemStack handler = handlerOf(stack);
		return handler == null ? 0 : handler.fill(fluid, mb, simulate);
	}

	public static int fillTank(ItemStack stack, TankFluid fluid, boolean simulate) {
		return fluid == null || fluid.isEmpty() ? 0 : fillTank(stack, fluid.getFluid(), fluid.getAmount(), simulate);
	}

	public static TankFluid drainTank(ItemStack stack, Fluid fluid, int mb, boolean simulate) {
		CustomFluidHandlerItemStack handler = handlerOf(stack);
		return handler == null ? TankFluid.EMPTY : handler.drain(fluid, mb, simulate);
	}

	public static TankFluid drainTank(ItemStack stack, TankFluid fluid, boolean simulate) {
		return fluid == null || fluid.isEmpty() ? TankFluid.EMPTY : drainTank(stack, fluid.getFluid(), fluid.getAmount(), simulate);
	}

	// ---- NBT format, shared by the live handler and the Transfer API storage ----

	private static String fluidKey(int tank) {
		return TAG_FLUID + tank;
	}

	private static String amountKey(int tank) {
		return TAG_AMOUNT + tank;
	}

	static TankFluid readTank(@Nullable CompoundTag tag, int tank) {
		if (tag == null || !tag.contains(fluidKey(tank)))
			return TankFluid.EMPTY;
		ResourceLocation id = ResourceLocation.tryParse(tag.getString(fluidKey(tank)));
		Fluid fluid = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(id);
		if (fluid == null || fluid == Fluids.EMPTY)
			return TankFluid.EMPTY;
		return new TankFluid(fluid, tag.getInt(amountKey(tank)));
	}

	static void writeTank(CompoundTag tag, int tank, TankFluid fluid) {
		if (fluid.isEmpty()) {
			tag.remove(fluidKey(tank));
			tag.remove(amountKey(tank));
		} else {
			tag.putString(fluidKey(tank), BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString());
			tag.putInt(amountKey(tank), fluid.getAmount());
		}
	}

	private TankFluid getStoredFluid(int tank) {
		return readTank(container.getTag(), tank);
	}

	private void setStoredFluid(int tank, TankFluid fluid) {
		CompoundTag tag = StackData.read(container);
		writeTank(tag, tank, fluid);
		container.setTag(tag.isEmpty() ? null : tag);
	}

	// ---- handler API (same shape as the Forge IFluidHandlerItem, in mB) ----

	public ItemStack getContainer() {
		return container;
	}

	public int getTanks() {
		return capacities.length;
	}

	public TankFluid getFluidInTank(int tank) {
		if (tank < 0 || tank >= getTanks())
			return TankFluid.EMPTY;
		return getStoredFluid(tank);
	}

	public int getTankCapacity(int tank) {
		if (tank < 0 || tank >= getTanks())
			return 0;
		return capacities[tank];
	}

	public boolean isFluidValid(int tank, Fluid fluid) {
		if (tank < 0 || tank >= getTanks())
			return false;
		return fluid != null && fluid != Fluids.EMPTY && fluid.is(fluidTags[tank]);
	}

	public boolean isFluidValid(int tank, TankFluid fluid) {
		return fluid != null && !fluid.isEmpty() && isFluidValid(tank, fluid.getFluid());
	}

	/** Fills the first valid tank with space; returns the accepted amount in mB. */
	public int fill(Fluid fluid, int mb, boolean simulate) {
		if (fluid == null || fluid == Fluids.EMPTY || mb <= 0)
			return 0;
		for (int tank = 0; tank < getTanks(); tank++) {
			if (!isFluidValid(tank, fluid))
				continue;
			TankFluid current = getStoredFluid(tank);
			// Different fluid already inside
			if (!current.isEmpty() && current.getFluid() != fluid)
				continue;
			int space = getTankCapacity(tank) - current.getAmount();
			if (space <= 0)
				continue;
			int fillAmount = Math.min(space, mb);
			if (!simulate)
				setStoredFluid(tank, new TankFluid(fluid, current.getAmount() + fillAmount));
			return fillAmount;
		}
		return 0;
	}

	public int fill(TankFluid resource, boolean simulate) {
		return resource == null || resource.isEmpty() ? 0 : fill(resource.getFluid(), resource.getAmount(), simulate);
	}

	/** Drains up to {@code mb} of {@code fluid} from the first tank holding it. */
	public TankFluid drain(Fluid fluid, int mb, boolean simulate) {
		if (fluid == null || fluid == Fluids.EMPTY || mb <= 0)
			return TankFluid.EMPTY;
		for (int tank = 0; tank < getTanks(); tank++) {
			TankFluid current = getStoredFluid(tank);
			if (current.isEmpty() || current.getFluid() != fluid)
				continue;
			return drainFrom(tank, current, mb, simulate);
		}
		return TankFluid.EMPTY;
	}

	public TankFluid drain(TankFluid resource, boolean simulate) {
		return resource == null || resource.isEmpty() ? TankFluid.EMPTY : drain(resource.getFluid(), resource.getAmount(), simulate);
	}

	/** Drains up to {@code maxDrain} mB from the first non-empty tank. */
	public TankFluid drain(int maxDrain, boolean simulate) {
		if (maxDrain <= 0)
			return TankFluid.EMPTY;
		for (int tank = 0; tank < getTanks(); tank++) {
			TankFluid current = getStoredFluid(tank);
			if (current.isEmpty())
				continue;
			return drainFrom(tank, current, maxDrain, simulate);
		}
		return TankFluid.EMPTY;
	}

	private TankFluid drainFrom(int tank, TankFluid current, int mb, boolean simulate) {
		int drained = Math.min(mb, current.getAmount());
		if (!simulate) {
			int remaining = current.getAmount() - drained;
			setStoredFluid(tank, remaining <= 0 ? TankFluid.EMPTY : new TankFluid(current.getFluid(), remaining));
		}
		return new TankFluid(current.getFluid(), drained);
	}

	// ---- Fabric Transfer API view (FluidStorage.ITEM) ----

	/** The tanks of the item in {@code context} as a Fabric fluid storage, one slot per tank. */
	public static Storage<FluidVariant> storage(ContainerItemContext context, int[] capacities, TagKey<Fluid>[] fluidTags) {
		List<TankStorage> tanks = new ArrayList<>(capacities.length);
		for (int i = 0; i < capacities.length; i++)
			tanks.add(new TankStorage(context, i, capacities[i], fluidTags[i]));
		return new CombinedStorage<>(tanks);
	}

	private static final class TankStorage extends SingleVariantItemStorage<FluidVariant> {
		private final int tank;
		private final int capacityMb;
		private final TagKey<Fluid> tag;

		TankStorage(ContainerItemContext context, int tank, int capacityMb, TagKey<Fluid> tag) {
			super(context);
			this.tank = tank;
			this.capacityMb = capacityMb;
			this.tag = tag;
		}

		@Override
		protected FluidVariant getBlankResource() {
			return FluidVariant.blank();
		}

		@Override
		protected FluidVariant getResource(ItemVariant currentVariant) {
			TankFluid fluid = readTank(currentVariant.getNbt(), tank);
			return fluid.isEmpty() ? FluidVariant.blank() : FluidVariant.of(fluid.getFluid());
		}

		@Override
		protected long getAmount(ItemVariant currentVariant) {
			TankFluid fluid = readTank(currentVariant.getNbt(), tank);
			return fluid.isEmpty() ? 0 : fluid.getAmount() * DROPLETS_PER_MB;
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return capacityMb * DROPLETS_PER_MB;
		}

		@Override
		protected ItemVariant getUpdatedVariant(ItemVariant currentVariant, FluidVariant newResource, long newAmount) {
			CompoundTag nbt = currentVariant.copyOrCreateNbt();
			int mb = (int) (newAmount / DROPLETS_PER_MB);
			writeTank(nbt, tank, newResource.isBlank() || mb <= 0 ? TankFluid.EMPTY : new TankFluid(newResource.getFluid(), mb));
			return ItemVariant.of(currentVariant.getItem(), nbt.isEmpty() ? null : nbt);
		}

		@Override
		protected boolean canInsert(FluidVariant resource) {
			// The NBT format only keeps the fluid id: fluids carrying NBT (potions...) are refused.
			return !resource.hasNbt() && resource.getFluid().is(tag);
		}

		/** Only whole mB are stored: round the droplet amounts down. */
		@Override
		public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
			return super.insert(resource, maxAmount - maxAmount % DROPLETS_PER_MB, transaction);
		}

		@Override
		public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
			return super.extract(resource, maxAmount - maxAmount % DROPLETS_PER_MB, transaction);
		}
	}
}
