package net.furtitwo.createstuffadditions.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

import java.util.function.Predicate;

/**
 * Optional Curios compatibility. Safe to call without Curios: every method answers "nothing equipped".
 * Classes touching the Curios API ({@link CuriosCompat}, {@link CuriosClientCompat}) are only loaded behind {@link #isLoaded()}.
 */
public final class Curios {
	public static final String MODID = "curios";
	private static Boolean loaded;

	private Curios() {
	}

	public static boolean isLoaded() {
		if (loaded == null)
			loaded = ModList.get().isLoaded(MODID);
		return loaded;
	}

	/** Called from the mod constructor: registers the curio behaviours (and renderers on the client) when Curios is present. */
	public static void init(IEventBus modBus) {
		if (isLoaded())
			CuriosCompat.init(modBus);
	}

	/** First stack matching {@code filter} in any Curios slot of {@code entity}, or {@link ItemStack#EMPTY}. */
	public static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		return isLoaded() ? CuriosCompat.findFirst(entity, filter) : ItemStack.EMPTY;
	}
}
