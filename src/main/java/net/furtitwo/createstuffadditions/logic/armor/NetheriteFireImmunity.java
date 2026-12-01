package net.furtitwo.createstuffadditions.logic.armor;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.CreateSaMod;

import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;

/**
 * Full netherite set (netherite diving helmet, netherite backtank with air or netherite jetpack, netherite leggings and boots)
 * makes the wearer fire immune. Each worn piece sets one bit in a persistent attachment; {@code NetheriteFireImuneMixin} reads the flag.
 */
public final class NetheriteFireImmunity {
	// PORT: Forge's entity.getPersistentData() keys "CreateStuffNetheriteDivingBits" / "CreateStuffFireImmune" become
	// persistent Fabric data attachments (saved with the entity, not copied on death, like Forge persistent data).
	// Values stored by the Forge build in "ForgeData" are not migrated: they are rebuilt on the next equipment change.
	public static final AttachmentType<Byte> NETHERITE_DIVING_BITS = AttachmentRegistry.<Byte>builder()
			.persistent(Codec.BYTE)
			.buildAndRegister(new ResourceLocation(CreateSaMod.MODID, "netherite_diving_bits"));
	public static final AttachmentType<Boolean> FIRE_IMMUNE = AttachmentRegistry.<Boolean>builder()
			.persistent(Codec.BOOL)
			.buildAndRegister(new ResourceLocation(CreateSaMod.MODID, "fire_immune"));

	private static final TagKey<Item> NETHERITE_CHEST_SUBSTITUTE = TagKey.create(Registries.ITEM, new ResourceLocation(CreateSaMod.MODID, "netherite_chest_substitute"));

	private NetheriteFireImmunity() {
	}

	/** Called from {@code onInitialize}: registers the attachments (class load) and the equipment listener. */
	public static void register() {
		// PORT: LivingEquipmentChangeEvent -> ServerEntityEvents.EQUIPMENT_CHANGE, fired from the same place
		// (LivingEntity equipment change detection, server side, once per changed slot).
		ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, previous, current) -> onLivingEquipmentChange(entity, slot, current));
	}

	private static void onLivingEquipmentChange(LivingEntity entity, EquipmentSlot slot, ItemStack to) {
		if (slot.getType() != EquipmentSlot.Type.ARMOR) {
			return;
		}
		if (slot == EquipmentSlot.HEAD) {
			if (isNetheriteDivingHelmet(to)) {
				setBit(entity, slot);
			} else {
				clearBit(entity, slot);
			}
		} else if (slot == EquipmentSlot.CHEST) {
			if (isNetheriteBacktank(to) && BacktankUtil.hasAirRemaining(to)) {
				setBit(entity, slot);
			} else if (entity.getItemBySlot(EquipmentSlot.CHEST).is(NETHERITE_CHEST_SUBSTITUTE)) {
				setBit(entity, slot);
			} else {
				clearBit(entity, slot);
			}
		} else if (slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET) {
			if (isNetheriteArmor(to)) {
				setBit(entity, slot);
			} else {
				clearBit(entity, slot);
			}
		}
	}

	public static boolean isNetheriteDivingHelmet(ItemStack stack) {
		return stack.getItem() instanceof DivingHelmetItem && isNetheriteArmor(stack);
	}

	public static boolean isNetheriteBacktank(ItemStack stack) {
		return stack.is(AllItemTags.PRESSURIZED_AIR_SOURCES.tag) && isNetheriteArmor(stack);
	}

	public static boolean isNetheriteArmor(ItemStack stack) {
		return stack.getItem() instanceof ArmorItem && stack.getItem().isFireResistant();
	}

	public static void setBit(LivingEntity entity, EquipmentSlot slot) {
		byte bits = entity.getAttachedOrElse(NETHERITE_DIVING_BITS, (byte) 0);
		if ((bits & 0b1111) == 0b1111) {
			return;
		}
		bits |= 1 << slot.getIndex();
		entity.setAttached(NETHERITE_DIVING_BITS, bits);
		if ((bits & 0b1111) == 0b1111) {
			setFireImmune(entity, true);
		}
	}

	public static void clearBit(LivingEntity entity, EquipmentSlot slot) {
		if (!entity.hasAttached(NETHERITE_DIVING_BITS)) {
			return;
		}
		byte bits = entity.getAttachedOrElse(NETHERITE_DIVING_BITS, (byte) 0);
		boolean prevFullSet = (bits & 0b1111) == 0b1111;
		bits &= ~(1 << slot.getIndex());
		entity.setAttached(NETHERITE_DIVING_BITS, bits);
		if (prevFullSet) {
			setFireImmune(entity, false);
		}
	}

	// TODO: sync to the client
	// The feature works without syncing because health and burning are calculated server-side and synced through vanilla code.
	// This method will not be called when the entity is wearing a full diving set on creation because the values are persistent.
	public static void setFireImmune(LivingEntity entity, boolean fireImmune) {
		entity.setAttached(FIRE_IMMUNE, fireImmune);
	}

	/** Read by {@code NetheriteFireImuneMixin} (Entity.fireImmune). */
	public static boolean isFireImmune(Entity entity) {
		return Boolean.TRUE.equals(entity.getAttached(FIRE_IMMUNE));
	}
}
