package net.furtitwo.createstuffadditions.client.equipment;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import net.furtitwo.createstuffadditions.item.armor.FuelableChestplateItem;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Client half of the powered chestplates: the baked custom armour model of each chestplate.
 * PORT: replaces Forge's {@code IClientItemExtensions#getHumanoidArmorModel} (and {@code IForgeItem#getArmorTexture}) by a Fabric
 * {@link ArmorRenderer}, registered for every chestplate that has a {@link ChestplateVisual}.
 */
public final class ChestplateArmorModel implements ArmorRenderer {
	public static final ChestplateArmorModel INSTANCE = new ChestplateArmorModel();

	private ChestplateArmorModel() {
	}

	/** Registers the armour renderer for every chestplate that has a custom visual. Client init, after item registration. */
	public static void register() {
		Item[] items = ChestplateVisuals.all().keySet().toArray(Item[]::new);
		if (items.length > 0)
			ArmorRenderer.register(INSTANCE, items);
	}

	@Override
	public void render(PoseStack ms, MultiBufferSource buffer, ItemStack stack, LivingEntity entity, EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
		if (slot != EquipmentSlot.CHEST || !(stack.getItem() instanceof FuelableChestplateItem item))
			return;
		ChestplateVisual visual = ChestplateVisuals.get(item);
		if (visual == null)
			return;
		HumanoidModel<LivingEntity> model = ArmorModelCache.armor(item, visual);
		// Same as HumanoidArmorLayer + ForgeHooksClient.getArmorModel: follow the wearer's pose, show only the chest parts
		contextModel.copyPropertiesTo(model);
		model.setAllVisible(false);
		model.body.visible = true;
		model.leftArm.visible = true;
		model.rightArm.visible = true;
		// PORT-TODO: armour trims are not rendered on the custom model (Forge's HumanoidArmorLayer drew them, Fabric's ArmorRenderer does not)
		ArmorRenderer.renderPart(ms, buffer, light, stack, model, item.armorTexture(stack, entity));
	}
}
