package net.furtitwo.createstuffadditions.compat;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.compat.accessories.Accessories;
import net.furtitwo.createstuffadditions.compat.trinkets.Trinkets;
import net.furtitwo.createstuffadditions.item.CuriosJetpackItem;

import java.util.function.Predicate;

/**
 * Back slot of the Back Jetpack (was Curios on Forge). On Fabric two optional slot mods are supported, Accessories and Trinkets,
 * each through its own compat package: callers only use this class, which answers "nothing equipped" when neither is installed.
 */
public final class BackSlot {
	private static final TagKey<Item> JETPACKS = TagKey.create(Registries.ITEM, new ResourceLocation("create_sa", "jetpack"));

	private BackSlot() {
	}

	/** True when a mod providing the back slot is installed: the Back Jetpack is craftable and listed only then. */
	public static boolean isAvailable() {
		return Accessories.isLoaded() || Trinkets.isLoaded();
	}

	/** Called from {@code CreateSaMod#onInitialize} (after item registration). */
	public static void init() {
		Accessories.init();
		Trinkets.init();
	}

	/** Called from {@code CreateSaClient#onInitializeClient}. */
	public static void initClient() {
		Accessories.initClient();
		Trinkets.initClient();
	}

	/** First stack matching {@code filter} in a back slot mod slot of {@code entity}, or {@link ItemStack#EMPTY}. */
	public static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		ItemStack found = Accessories.findFirst(entity, filter);
		return found.isEmpty() ? Trinkets.findFirst(entity, filter) : found;
	}

	/**
	 * Tick of a Back Jetpack worn in a slot, shared by both slot mods (ticked on both sides, like Curios' {@code curioTick}).
	 *
	 * @param clearSlot empties the slot the jetpack is in
	 */
	public static void tickJetpack(ItemStack stack, LivingEntity entity, Runnable clearSlot) {
		if (!(entity instanceof Player player) || !(stack.getItem() instanceof CuriosJetpackItem jetpack))
			return;
		if (player.getItemBySlot(EquipmentSlot.CHEST).is(JETPACKS)) {
			dropSecondJetpack(player, stack, clearSlot);
			return;
		}
		jetpack.tickInCurioSlot(stack, player);
	}

	/** A jetpack chestplate is already worn: the back jetpack leaves its slot and is tossed like with the drop key. Server side. */
	private static void dropSecondJetpack(Player player, ItemStack stack, Runnable clearSlot) {
		if (player.level().isClientSide())
			return;
		ItemStack dropped = stack.copy();
		clearSlot.run();
		player.drop(dropped, false, true);
		player.displayClientMessage(Component.translatable("message.create_sa.only_one_jetpack"), true);
	}
}
