package net.furtitwo.createstuffadditions.item;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.Level;

import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.furtitwo.createstuffadditions.item.armor.CSAArmorMaterials;
import net.furtitwo.createstuffadditions.item.armor.JetpackItem;

import org.jetbrains.annotations.Nullable;

import io.github.fabricators_of_create.porting_lib.item.EquipmentItem;

import java.util.List;

/**
 * Steam jetpack worn in the Accessories or Trinkets "back" slot (Curios on Forge), so the chest slot stays free for real armour.
 * Same flight model and stats as the brass jetpack. The item itself never references a slot mod: the slot behaviour
 * (tick, renderer) is attached by {@code compat.BackSlot} only when Accessories or Trinkets is loaded, and the item is only craftable then.
 * It can never be worn as a chestplate (no chest slot, no armour attributes).
 * PORT: class name and item id {@code curios_jetpack} kept so worlds and recipes stay compatible.
 */
public class CuriosJetpackItem extends JetpackItem implements EquipmentItem {
	public static final String TEXTURE_PREFIX = "create_sa:textures/entities/curios_jetpack/curios_jetpack_";
	private static final ResourceLocation TEXTURE = new ResourceLocation(TEXTURE_PREFIX + "1.png");

	public CuriosJetpackItem() {
		super(CSAArmorMaterials.BRASS_JETPACK, new Item.Properties(), FuelType.STEAM, "curios_jetpack", false, BrassJetpackItem.STATS);
	}

	/** Called every tick by the Accessories / Trinkets back slot on both sides, like {@code inventoryTick} for a worn chestplate. */
	public void tickInCurioSlot(ItemStack stack, Player player) {
		tickWorn(stack, player.level(), player);
	}

	/** Same as {@link #tickInCurioSlot}, named after the Fabric accessory API. */
	public void tickInAccessorySlot(ItemStack stack, Player player) {
		tickInCurioSlot(stack, player);
	}

	/**
	 * Main hand: the chest armour slot refuses it ({@code canEquip}) and right-click / dispensers never put it there.
	 * PORT: Forge IForgeItem#getEquipmentSlot(ItemStack) -> Porting-Lib EquipmentItem (its mixin on
	 * LivingEntity#getEquipmentSlotForItem). The no-arg ArmorItem#getEquipmentSlot() still says CHEST, so chest
	 * enchantments keep applying, as on Forge.
	 */
	@Override
	public @Nullable EquipmentSlot getEquipmentSlot(ItemStack stack) {
		return EquipmentSlot.MAINHAND;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		return InteractionResultHolder.pass(player.getItemInHand(hand));
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
		return ImmutableMultimap.of();
	}

	@Override
	public ResourceLocation armorTexture(ItemStack stack, Entity entity) {
		return TEXTURE;
	}

	@Override
	protected void appendShiftLines(@Nullable Level level, List<Component> list) {
		list.add(Component.translatable("item_desc.curios_jetpack.slot"));
	}
}
