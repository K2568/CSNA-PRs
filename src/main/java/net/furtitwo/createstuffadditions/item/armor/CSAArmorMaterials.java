package net.furtitwo.createstuffadditions.item.armor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Supplier;

/**
 * Every armour material of the mod. Ids and values are unchanged from the MCreator versions.
 * Powered chestplates use an invisible texture layer (their visible geometry comes from the custom armour models)
 * and have no durability; the plain sets get their durability from {@link CSAArmorItem}.
 * Defense: helmet 2, leggings 5, the given boots and chestplate values; enchantability 9.
 */
public enum CSAArmorMaterials implements ArmorMaterial {
	ANDESITE_JETPACK("andesite_jetpack", 6, () -> Ingredient.of(Items.IRON_INGOT, Blocks.ANDESITE), 0f, 0f),
	BRASS_JETPACK("brass_jetpack", 6, () -> Ingredient.EMPTY, 0f, 0.1f),
	COPPER_JETPACK("copper_jetpack", 6, () -> Ingredient.of(Items.COPPER_INGOT), 0f, 0f),
	NETHERITE_JETPACK("netherite_jetpack", 8, () -> Ingredient.of(Items.NETHERITE_INGOT), 3f, 0.1f),
	ANDESITE_EXOSKELETON("andesite_exoskeleton", 7, () -> Ingredient.of(Items.IRON_INGOT, Blocks.ANDESITE), 0f, 0f),
	BRASS_EXOSKELETON("brass_exoskeleton", 8, () -> Ingredient.of(tag("c:brass_ingots")), 0f, 0.1f),
	COPPER_EXOSKELETON("copper_exoskeleton", 6, () -> Ingredient.of(Items.COPPER_INGOT), 0f, 0f),
	NETHERITE_EXOSKELETON("netherite_exoskeleton", 9, () -> Ingredient.of(Items.NETHERITE_INGOT), 3f, 0.1f),
	// Plain armour sets, textured by their own layer (textures/models/armor/<name>_layer_1/2.png)
	BRASS("create_sa:brass", 2, 7, SoundEvents.ARMOR_EQUIP_GOLD, () -> Ingredient.of(tag("c:brass_ingots")), 0f, 0.1f),
	COPPER("create_sa:copper", 1, 6, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(tag("c:copper_ingots")), 0f, 0f),
	ZINC("create_sa:zinc", 2, 6, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(tag("c:zinc_ingots")), 0f, 0f),
	SLIME("create_sa:slime", 2, 6, SoundEvents.SLIME_BLOCK_PLACE, () -> Ingredient.of(Items.SLIME_BALL), 0f, 0f);

	/** Vanilla base durability per slot (boots, leggings, chestplate, helmet), times the durability multiplier. */
	private static final int[] HEALTH_PER_SLOT = {13, 15, 16, 11};

	private final String name;
	private final int boots, chest;
	private final SoundEvent equipSound;
	private final LazyLoadedValue<Ingredient> repair;
	private final float toughness, knockback;

	/** Powered chestplate material: netherite equip sound and an invisible texture layer. */
	CSAArmorMaterials(String id, int chest, Supplier<Ingredient> repair, float toughness, float knockback) {
		this("create_sa:invisible", 2, chest, SoundEvents.ARMOR_EQUIP_NETHERITE, repair, toughness, knockback);
	}

	CSAArmorMaterials(String layer, int boots, int chest, SoundEvent equipSound, Supplier<Ingredient> repair, float toughness, float knockback) {
		this.name = layer;
		this.boots = boots;
		this.chest = chest;
		this.equipSound = equipSound;
		this.repair = new LazyLoadedValue<>(repair);
		this.toughness = toughness;
		this.knockback = knockback;
	}

	public static int durability(ArmorItem.Type type, int multiplier) {
		return HEALTH_PER_SLOT[type.getSlot().getIndex()] * multiplier;
	}

	/** PORT: Forge ItemTags.create + forge:ingots/* -> vanilla TagKey.create on the Fabric conventional c:*_ingots tags (c:brass_ingots / c:zinc_ingots come from Create Fabric). */
	private static TagKey<Item> tag(String id) {
		return TagKey.create(Registries.ITEM, new ResourceLocation(id));
	}

	@Override
	public int getDurabilityForType(ArmorItem.Type type) {
		return 0;
	}

	@Override
	public int getDefenseForType(ArmorItem.Type type) {
		return switch (type) {
			case BOOTS -> boots;
			case LEGGINGS -> 5;
			case CHESTPLATE -> chest;
			case HELMET -> 2;
		};
	}

	@Override
	public int getEnchantmentValue() {
		return 9;
	}

	@Override
	public SoundEvent getEquipSound() {
		return equipSound;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return repair.get();
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public float getToughness() {
		return toughness;
	}

	@Override
	public float getKnockbackResistance() {
		return knockback;
	}
}
