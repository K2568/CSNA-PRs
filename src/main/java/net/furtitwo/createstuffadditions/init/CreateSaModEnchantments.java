package net.furtitwo.createstuffadditions.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import net.furtitwo.createstuffadditions.enchantment.CSAEnchantment;
import net.furtitwo.createstuffadditions.util.RegistryEntry;

/** Same ids, weights, max levels and exclusivity as the 1.21 data-driven enchantments. */
public class CreateSaModEnchantments {
	private static final TagKey<Item> JETPACKS = TagKey.create(Registries.ITEM, new ResourceLocation("create_sa:jetpack"));
	private static final EquipmentSlot[] ANY = EquipmentSlot.values();

	public static final RegistryEntry<Enchantment> ABOVE_THE_CLOUDS = register("above_the_clouds",
			new CSAEnchantment(Enchantment.Rarity.VERY_RARE, item -> item.builtInRegistryHolder().is(JETPACKS), 1, null, ANY));
	public static final RegistryEntry<Enchantment> DIGGING = register("digging",
			new CSAEnchantment(Enchantment.Rarity.COMMON, item -> item == CreateSaModItems.PORTABLE_DRILL.get(), 1, null, ANY));
	public static final RegistryEntry<Enchantment> CHUNK_EATER = register("chunk_eater",
			new CSAEnchantment(Enchantment.Rarity.RARE, item -> item == CreateSaModItems.PORTABLE_DRILL.get(), 8, CreateSaModEnchantments.DIGGING, EquipmentSlot.MAINHAND));
	public static final RegistryEntry<Enchantment> GRAVITY_GUN = register("gravity_gun",
			new CSAEnchantment(Enchantment.Rarity.COMMON, item -> item == CreateSaModItems.BLOCK_PICKER.get(), 1, null, ANY));
	public static final RegistryEntry<Enchantment> HELLFIRE = register("hellfire",
			new CSAEnchantment(Enchantment.Rarity.COMMON, item -> item == CreateSaModItems.FLAMETHROWER.get(), 1, null, ANY));
	public static final RegistryEntry<Enchantment> IMPACT = register("impact",
			new CSAEnchantment(Enchantment.Rarity.COMMON, item -> item == CreateSaModItems.GRAPPLIN_WHISK.get(), 3, null, ANY));

	private static RegistryEntry<Enchantment> register(String name, Enchantment enchantment) {
		return RegistryEntry.register(BuiltInRegistries.ENCHANTMENT, name, () -> enchantment);
	}

	public static int level(ItemStack stack, RegistryEntry<Enchantment> enchantment) {
		return EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), stack);
	}

	/** Forces class loading (and so registration) from {@code CreateSaMod.onInitialize()}. */
	public static void init() {
	}
}
