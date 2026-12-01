package net.furtitwo.createstuffadditions.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.RegistryObject;
import net.furtitwo.createstuffadditions.init.CreateSaModEnchantments;
import java.util.Map.Entry;
import net.minecraft.world.item.enchantment.Enchantment;

import net.furtitwo.createstuffadditions.network.CreateSaModVariables.MapVariables;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Shows the mod's enchantments that the server config disables as a red "Name [Disabled]" line,
 * on enchanted items and on enchanted books. Uses the server values synced through the map variables.
 */
@Mod.EventBusSubscriber(Dist.CLIENT)
public final class DisabledEnchantmentTooltip {
	/** Enchantment -> "is enabled" flag. */
	private static final Map<RegistryObject<Enchantment>, Predicate<MapVariables>> TOGGLES = Map.of(
			CreateSaModEnchantments.ABOVE_THE_CLOUDS, v -> v.enableAboveCloudEnchant,
			CreateSaModEnchantments.DIGGING, v -> v.enableDiggingEnchant,
			CreateSaModEnchantments.CHUNK_EATER, v -> v.enableChunkEaterEnchant,
			CreateSaModEnchantments.IMPACT, v -> v.enableImpactEnchant,
			CreateSaModEnchantments.GRAVITY_GUN, v -> v.enableGravityGunEnchant,
			CreateSaModEnchantments.HELLFIRE, v -> v.enableHellfireEnchant);

	private DisabledEnchantmentTooltip() {
	}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		var level = Minecraft.getInstance().level;
		if (level == null)
			return;
		ItemStack stack = event.getItemStack();
		// Covers both enchanted items and enchanted books (stored enchantments)
		Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
		if (enchants.isEmpty())
			return;
		MapVariables vars = MapVariables.get(level);
		List<Component> lines = event.getToolTip();
		for (Entry<RegistryObject<Enchantment>, Predicate<MapVariables>> toggle : TOGGLES.entrySet()) {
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
