package net.furtitwo.createstuffadditions.logic.tank;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.furtitwo.createstuffadditions.fuel.FuelRefuel;
import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.init.CreateSaModParticleTypes;

/**
 * Tossing (Q) a water container or a burnable item while holding a fillable / fuelable item in the off hand pours the
 * tossed stack into that item instead of dropping it: as many items as the tank can take, the rest and the empty
 * containers are given back.
 * <p>
 * PORT: Forge's {@code ItemTossEvent} does not exist on Fabric. {@link #onItemToss} is called by the mixins
 * {@code mixins.fuel.PlayerTossMixin} (head of {@code Player#drop(ItemStack, boolean)}, where Forge fired the event)
 * and {@code mixins.fuel.ServerPlayerTossMixin} (the Q key, {@code ServerPlayer#drop(boolean)}).
 */
public final class TossRefuelling {
	private static final double EFFECT_HEIGHT = 1.45;

	private TossRefuelling() {
	}

	/**
	 * @param tossed the stack about to be dropped (already removed from the inventory)
	 * @return true when the stack was used: the caller must not spawn the item entity (Forge: event canceled)
	 */
	public static boolean onItemToss(Player player, ItemStack tossed) {
		if (tossed.isEmpty())
			return false;
		ItemStack target = player.getOffhandItem();
		FuelRefuel.Source source = FuelRefuel.sourceOf(tossed, target.is(TankFilling.FILLABLE), target.is(TankFilling.FUELABLE));
		if (source == null)
			return false;
		int count = FuelRefuel.itemsToUse(target, source, tossed.getCount(), true);
		if (count <= 0)
			return false; // tank full: drop normally
		// the tossed stack is not dropped: hand back what was not used
		ItemStack containers = FuelRefuel.pour(target, source, count);
		FuelRefuel.giveToPlayer(player, containers);
		if (count < tossed.getCount()) {
			ItemStack rest = tossed.copy();
			rest.setCount(tossed.getCount() - count);
			FuelRefuel.giveToPlayer(player, rest);
		}
		boolean water = source.resource() == FuelType.Resource.WATER;
		Level level = player.level();
		if (level instanceof ServerLevel server) {
			ParticleOptions particle = water ? (ParticleOptions) CreateSaModParticleTypes.WATER_CLOUD.get() : ParticleTypes.LARGE_SMOKE;
			server.sendParticles(particle, player.getX(), player.getY() + EFFECT_HEIGHT, player.getZ(), 2, 0.2, 0.2, 0.2, 0);
		}
		TankFilling.playSound(level, player.getX(), player.getY(), player.getZ(), source.sound(), 1f, 0.5f);
		return true;
	}
}
