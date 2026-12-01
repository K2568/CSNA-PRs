package net.furtitwo.createstuffadditions.enchantment;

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
 */
public class CSAEnchantment extends Enchantment {
	private final int maxLevel;
	private final Supplier<Enchantment> exclusive;

	public CSAEnchantment(Rarity rarity, String categoryName, Predicate<Item> supported, int maxLevel, Supplier<Enchantment> exclusive, EquipmentSlot... slots) {
		super(rarity, EnchantmentCategory.create("create_sa_" + categoryName, supported), slots);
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

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return category.canEnchant(stack.getItem());
	}
}
