package net.furtitwo.createstuffadditions.compat.trinkets;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.compat.BackSlot;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;

import java.util.function.Predicate;

/**
 * Trinkets API calls. Only loaded when Trinkets is present (see {@link Trinkets}).
 * Trinkets ships the {@code chest/back} slot but gives it to no entity: {@code data/trinkets/entities/create_sa.json} gives it to
 * players, and the item tag {@code data/trinkets/tags/items/chest/back.json} lets the jetpack in.
 */
final class TrinketsCompat {
	private TrinketsCompat() {
	}

	static void init() {
		TrinketsApi.registerTrinket(CreateSaModItems.CURIOS_JETPACK.get(), new Trinket() {
			/** Ticked on both sides by Trinkets' LivingEntity tick. */
			@Override
			public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
				BackSlot.tickJetpack(stack, entity, () -> slot.inventory().setItem(slot.index(), ItemStack.EMPTY));
			}
		});
	}

	static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		return TrinketsApi.getTrinketComponent(entity)
				.map(component -> component.getEquipped(filter))
				.filter(list -> !list.isEmpty())
				.map(list -> list.get(0).getB())
				.orElse(ItemStack.EMPTY);
	}
}
