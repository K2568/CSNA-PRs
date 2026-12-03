package net.furtitwo.createstuffadditions.compat.accessories;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.loader.api.FabricLoader;

import java.util.function.Predicate;

/**
 * Optional Accessories compatibility (one of the two back slot mods, see {@code compat.BackSlot}). Safe to call without Accessories: every method answers
 * "nothing equipped". Classes touching the Accessories API ({@link AccessoriesCompat}, {@link AccessoriesClientCompat}) are only
 * loaded behind {@link #isLoaded()}.
 */
public final class Accessories {
	public static final String MODID = "accessories";
	private static Boolean loaded;

	private Accessories() {
	}

	public static boolean isLoaded() {
		if (loaded == null)
			loaded = FabricLoader.getInstance().isModLoaded(MODID);
		return loaded;
	}

	/** Called from {@code CreateSaMod#onInitialize} (after item registration): registers the accessory behaviour when Accessories is present. */
	public static void init() {
		if (isLoaded())
			AccessoriesCompat.init();
	}

	/** Called from {@code CreateSaClient#onInitializeClient}: registers the back jetpack renderer when Accessories is present. */
	public static void initClient() {
		if (isLoaded())
			AccessoriesClientCompat.registerRenderers();
	}

	/** First stack matching {@code filter} in any Accessories slot of {@code entity}, or {@link ItemStack#EMPTY}. */
	public static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		return isLoaded() ? AccessoriesCompat.findFirst(entity, filter) : ItemStack.EMPTY;
	}
}
