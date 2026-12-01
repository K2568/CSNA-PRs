package net.furtitwo.createstuffadditions.fuel;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * PORT: replaces Forge's {@code FluidStack} inside the mod. An amount of one fluid, in mB (the mod's internal unit).
 * Fabric's Transfer API counts in droplets (81 per mB); the conversion only happens at the Transfer API boundary
 * ({@code CustomFluidHandlerItemStack#storage}).
 */
public record TankFluid(Fluid fluid, int amount) {
	public static final TankFluid EMPTY = new TankFluid(Fluids.EMPTY, 0);

	public Fluid getFluid() {
		return fluid;
	}

	public int getAmount() {
		return amount;
	}

	public boolean isEmpty() {
		return fluid == Fluids.EMPTY || amount <= 0;
	}

	public boolean isFluidEqual(TankFluid other) {
		return other != null && fluid == other.fluid;
	}
}
