package net.furtitwo.createstuffadditions.init;

import net.furtitwo.createstuffadditions.init.CreateSaModEnchantments;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import net.furtitwo.createstuffadditions.enchantment.CSAEnchantment;
import net.furtitwo.createstuffadditions.CreateSaMod;

/** Same ids, weights, max levels and exclusivity as the 1.21 data-driven enchantments. */
public class CreateSaModEnchantments {
	public static final DeferredRegister<Enchantment> REGISTRY = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, CreateSaMod.MODID);
	private static final TagKey<Item> JETPACKS = ItemTags.create(new ResourceLocation("create_sa:jetpack"));
	private static final EquipmentSlot[] ANY = EquipmentSlot.values();

	public static final RegistryObject<Enchantment> ABOVE_THE_CLOUDS = REGISTRY.register("above_the_clouds",
			() -> new CSAEnchantment(Enchantment.Rarity.VERY_RARE, "jetpack", item -> item.builtInRegistryHolder().is(JETPACKS), 1, null, ANY));
	public static final RegistryObject<Enchantment> DIGGING = REGISTRY.register("digging",
			() -> new CSAEnchantment(Enchantment.Rarity.COMMON, "portable_drill", item -> item == CreateSaModItems.PORTABLE_DRILL.get(), 1, null, ANY));
	public static final RegistryObject<Enchantment> CHUNK_EATER = REGISTRY.register("chunk_eater",
			() -> new CSAEnchantment(Enchantment.Rarity.RARE, "portable_drill_chunk", item -> item == CreateSaModItems.PORTABLE_DRILL.get(), 8, CreateSaModEnchantments.DIGGING, EquipmentSlot.MAINHAND));
	public static final RegistryObject<Enchantment> GRAVITY_GUN = REGISTRY.register("gravity_gun",
			() -> new CSAEnchantment(Enchantment.Rarity.COMMON, "block_picker", item -> item == CreateSaModItems.BLOCK_PICKER.get(), 1, null, ANY));
	public static final RegistryObject<Enchantment> HELLFIRE = REGISTRY.register("hellfire",
			() -> new CSAEnchantment(Enchantment.Rarity.COMMON, "flamethrower", item -> item == CreateSaModItems.FLAMETHROWER.get(), 1, null, ANY));
	public static final RegistryObject<Enchantment> IMPACT = REGISTRY.register("impact",
			() -> new CSAEnchantment(Enchantment.Rarity.COMMON, "grapplin_whisk", item -> item == CreateSaModItems.GRAPPLIN_WHISK.get(), 3, null, ANY));

	public static int level(ItemStack stack, RegistryObject<Enchantment> enchantment) {
		return EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), stack);
	}
}
