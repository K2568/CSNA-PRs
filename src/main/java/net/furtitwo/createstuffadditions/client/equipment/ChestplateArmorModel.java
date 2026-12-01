package net.furtitwo.createstuffadditions.client.equipment;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Client half of {@code FuelableChestplateItem#initializeClient}: the baked custom armour model of each powered chestplate. */
public final class ChestplateArmorModel {
	private ChestplateArmorModel() {
	}

	public static IClientItemExtensions extensions(Item item) {
		return new IClientItemExtensions() {
			@Override
			public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
				ChestplateVisual visual = ChestplateVisuals.get(item);
				return visual == null ? original : ArmorModelCache.armor(item, visual);
			}
		};
	}
}
