package net.furtitwo.createstuffadditions.compat.trinkets;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.loader.api.FabricLoader;

import java.util.function.Predicate;

/**
 * Optional Trinkets compatibility (one of the two back slot mods, see {@code compat.BackSlot}). Safe to call without Trinkets:
 * every method answers "nothing equipped". Classes touching the Trinkets API ({@link TrinketsCompat}, {@link TrinketsClientCompat})
 * are only loaded behind {@link #isLoaded()}.
 */
public final class Trinkets {
	public static final String MODID = "trinkets";
	private static Boolean loaded;

	private Trinkets() {
	}

	/**
	 * True only for the real Trinkets mod. A mod that merely "provides" the trinkets id (Accessories' Trinkets compat layer) routes
	 * the Trinkets API into Accessories, where the jetpack is already handled: using both would tick and render it twice.
	 */
	public static boolean isLoaded() {
		if (loaded == null)
			loaded = FabricLoader.getInstance().getModContainer(MODID).map(mod -> MODID.equals(mod.getMetadata().getId())).orElse(false);
		return loaded;
	}

	/** Registers the trinket behaviour when Trinkets is present (after item registration). */
	public static void init() {
		if (isLoaded())
			TrinketsCompat.init();
	}

	/** Registers the back jetpack renderer when Trinkets is present. Client side. */
	public static void initClient() {
		if (isLoaded())
			TrinketsClientCompat.registerRenderers();
	}

	/** First stack matching {@code filter} in any Trinkets slot of {@code entity}, or {@link ItemStack#EMPTY}. */
	public static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		return isLoaded() ? TrinketsCompat.findFirst(entity, filter) : ItemStack.EMPTY;
	}
}
