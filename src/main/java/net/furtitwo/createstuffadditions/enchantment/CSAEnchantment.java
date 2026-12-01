package net.furtitwo.createstuffadditions.enchantment;

import io.github.fabricators_of_create.porting_lib.enchant.CustomEnchantingTableBehaviorEnchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Every enchantment of the mod (the 1.21 version defines them in data/create_sa/enchantment/*.json).
 * Costs: min 1 + 10 per level above the first, max min + 50. Config-disabled enchantments can still be applied;
 * their effect is skipped and the tooltip marks them "[Disabled]".
 * <p>
 * Fabric: Forge's {@code EnchantmentCategory.create(name, predicate)} (enum extension) does not exist. The item
 * filter is kept as a predicate and applied through Porting-Lib's {@link CustomEnchantingTableBehaviorEnchantment}
 * (shipped with Create Fabric): its mixins route both the enchanting table
 * ({@code EnchantmentHelper.getAvailableEnchantmentResults}) and {@code Enchantment.canEnchant} (anvil, /enchant,
 * enchant_randomly) to {@link #canApplyAtEnchantingTable}. This replaces the dead Forge override
 * {@code IForgeEnchantment.canApplyAtEnchantingTable}.
 */
public class CSAEnchantment extends Enchantment implements CustomEnchantingTableBehaviorEnchantment {
	private final Predicate<Item> supported;
	private final int maxLevel;
	private final Supplier<Enchantment> exclusive;

	public CSAEnchantment(Rarity rarity, Predicate<Item> supported, int maxLevel, Supplier<Enchantment> exclusive, EquipmentSlot... slots) {
		// PORT-TODO: no custom EnchantmentCategory on Fabric; BREAKABLE is only a placeholder (filtering is done by
		// the predicate below). Side effect: vanilla code that reads the category directly (creative tab book lists)
		// treats these enchantments as BREAKABLE ones.
		super(rarity, EnchantmentCategory.BREAKABLE, slots);
		this.supported = supported;
		this.maxLevel = maxLevel;
		this.exclusive = exclusive;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public int getMinCost(int level) {
		return 1 + 10 * (level - 1);
	}

	@Override
	public int getMaxCost(int level) {
		return getMinCost(level) + 50;
	}

	@Override
	protected boolean checkCompatibility(Enchantment other) {
		if (exclusive != null && other == exclusive.get())
			return false;
		return super.checkCompatibility(other);
	}

	/** Used without Porting-Lib's mixin too (anvil, /enchant, loot functions). */
	@Override
	public boolean canEnchant(ItemStack stack) {
		return supported.test(stack.getItem());
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return supported.test(stack.getItem());
	}
}
