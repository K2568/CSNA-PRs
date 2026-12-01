package net.furtitwo.createstuffadditions.client;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.furtitwo.createstuffadditions.init.CreateSaModEnchantments;
import java.util.Map.Entry;
import net.minecraft.world.item.enchantment.Enchantment;

import net.furtitwo.createstuffadditions.network.CreateSaModVariables.MapVariables;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Shows the mod's enchantments that the server config disables as a red "Name [Disabled]" line,
 * on enchanted items and on enchanted books. Uses the server values synced through the map variables.
 */
public final class DisabledEnchantmentTooltip {
	/** Enchantment -> "is enabled" flag. */
	private static final Map<Supplier<? extends Enchantment>, Predicate<MapVariables>> TOGGLES = Map.of(
			CreateSaModEnchantments.ABOVE_THE_CLOUDS, v -> v.enableAboveCloudEnchant,
			CreateSaModEnchantments.DIGGING, v -> v.enableDiggingEnchant,
			CreateSaModEnchantments.CHUNK_EATER, v -> v.enableChunkEaterEnchant,
			CreateSaModEnchantments.IMPACT, v -> v.enableImpactEnchant,
			CreateSaModEnchantments.GRAVITY_GUN, v -> v.enableGravityGunEnchant,
			CreateSaModEnchantments.HELLFIRE, v -> v.enableHellfireEnchant);

	private DisabledEnchantmentTooltip() {
	}

	/** PORT: Forge {@code ItemTooltipEvent} -> Fabric {@link ItemTooltipCallback} (also fired last, after the enchantment lines). Client init. */
	public static void register() {
		ItemTooltipCallback.EVENT.register(DisabledEnchantmentTooltip::onTooltip);
	}

	private static void onTooltip(ItemStack stack, TooltipFlag flag, List<Component> lines) {
		var level = Minecraft.getInstance().level;
		if (level == null)
			return;
		// Covers both enchanted items and enchanted books (stored enchantments)
		Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
		if (enchants.isEmpty())
			return;
		MapVariables vars = MapVariables.get(level);
		for (Entry<Supplier<? extends Enchantment>, Predicate<MapVariables>> toggle : TOGGLES.entrySet()) {
			Integer lvl = enchants.get(toggle.getKey().get());
			if (lvl == null || toggle.getValue().test(vars))
				continue;
			Component original = toggle.getKey().get().getFullname(lvl);
			int index = lines.indexOf(original);
			if (index >= 0)
				lines.set(index, original.copy().withStyle(ChatFormatting.RED).append(" ")
						.append(Component.translatableWithFallback("tooltip.create_sa.enchantment_disabled", "[Disabled]")));
		}
	}
}
