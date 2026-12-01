package net.furtitwo.createstuffadditions.logic.tank;

import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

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
 */
@Mod.EventBusSubscriber
public final class TossRefuelling {
	private static final double EFFECT_HEIGHT = 1.45;

	private TossRefuelling() {
	}

	@SubscribeEvent
	public static void onItemToss(ItemTossEvent event) {
		Player player = event.getPlayer();
		ItemStack target = player.getOffhandItem();
		ItemStack tossed = event.getEntity().getItem();
		FuelRefuel.Source source = FuelRefuel.sourceOf(tossed, target.is(TankFilling.FILLABLE), target.is(TankFilling.FUELABLE));
		if (source == null)
			return;
		int count = FuelRefuel.itemsToUse(target, source, tossed.getCount(), true);
		if (count <= 0)
			return; // tank full: drop normally
		event.setCanceled(true); // the tossed entity is removed: hand back what was not used
		ItemStack containers = FuelRefuel.pour(target, source, count);
		if (!containers.isEmpty())
			ItemHandlerHelper.giveItemToPlayer(player, containers);
		if (count < tossed.getCount()) {
			ItemStack rest = tossed.copy();
			rest.setCount(tossed.getCount() - count);
			ItemHandlerHelper.giveItemToPlayer(player, rest);
		}
		boolean water = source.resource() == FuelType.Resource.WATER;
		Level level = player.level();
		if (level instanceof ServerLevel server) {
			ParticleOptions particle = water ? (ParticleOptions) CreateSaModParticleTypes.WATER_CLOUD.get() : ParticleTypes.LARGE_SMOKE;
			server.sendParticles(particle, player.getX(), player.getY() + EFFECT_HEIGHT, player.getZ(), 2, 0.2, 0.2, 0.2, 0);
		}
		TankFilling.playSound(level, player.getX(), player.getY(), player.getZ(), source.sound(), 1f, 0.5f);
	}
}
