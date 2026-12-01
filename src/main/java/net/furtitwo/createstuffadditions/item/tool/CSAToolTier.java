package net.furtitwo.createstuffadditions.item.tool;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import net.furtitwo.createstuffadditions.init.CreateSaModItems;

import com.simibubi.create.AllItems;

import java.util.function.Supplier;

/** Tool materials. Values are those of the former per-item MCreator tiers. */
public enum CSAToolTier implements Tier {
	BRASS(450, 8f, 3, 14, () -> Ingredient.of(tag("c:brass_ingots"))),
	COPPER(131, 5f, 2, 11, () -> Ingredient.of(tag("c:copper_ingots"))),
	/** The copper hoe always had its own, faster tier. */
	COPPER_HOE(131, 8f, 3, 11, () -> Ingredient.of(tag("c:copper_ingots"))),
	ZINC(250, 7f, 2, 11, () -> Ingredient.of(tag("c:zinc_ingots"))),
	ROSE_QUARTZ(1644, 9f, 3, 14, () -> Ingredient.of(new net.minecraft.world.item.ItemStack(Items.GOLD_INGOT), AllItems.POLISHED_ROSE_QUARTZ.asStack(1))),
	BLAZING(450, 12f, 3, 2, () -> Ingredient.of(Items.GOLD_INGOT, Items.BLAZE_POWDER)),
	EXPERIENCE(270, 7f, 2, 800, () -> Ingredient.of(CreateSaModItems.HEAP_OF_EXPERIENCE.get()));

	private final int uses;
	private final float speed;
	private final int level;
	private final int enchantmentValue;
	private final Supplier<Ingredient> repair;

	CSAToolTier(int uses, float speed, int level, int enchantmentValue, Supplier<Ingredient> repair) {
		this.uses = uses;
		this.speed = speed;
		this.level = level;
		this.enchantmentValue = enchantmentValue;
		this.repair = repair;
	}

	/** PORT: Forge ItemTags.create + forge:ingots/* -> vanilla TagKey.create on the Fabric conventional c:*_ingots tags. */
	private static TagKey<net.minecraft.world.item.Item> tag(String id) {
		return TagKey.create(Registries.ITEM, new ResourceLocation(id));
	}

	@Override
	public int getUses() {
		return uses;
	}

	@Override
	public float getSpeed() {
		return speed;
	}

	@Override
	public float getAttackDamageBonus() {
		return 0;
	}

	@Override
	public int getLevel() {
		return level;
	}

	@Override
	public int getEnchantmentValue() {
		return enchantmentValue;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return repair.get();
	}
}
