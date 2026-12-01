package net.furtitwo.createstuffadditions.item.tool;

import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import com.jamieswhiteshirt.reachentityattributes.ReachEntityAttributes;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Generic tools: one class per vanilla tool type, configured by a {@link Tier}, attack stats and a {@link ToolBehaviour}.
 * Replaces the 27 MCreator tool classes that only differed by these values.
 * PORT-TODO: the blazing tool models used Forge's item_layers loader to draw their *_glow layer fullbright; on Fabric they
 * are plain item/handheld models, so the glow layer is lit like the rest of the item (no emissive item layer on 1.20.1
 * without a custom model loader; Porting-Lib's porting_lib:item_layers does not resolve the handheld parent transforms).
 */
public final class CSATools {
	/**
	 * The vanilla {@code Item.BASE_ATTACK_DAMAGE_UUID / BASE_ATTACK_SPEED_UUID} objects themselves: the tooltip shows the green
	 * "When in Main Hand: X Attack Damage" lines only when the modifier id is that exact instance ({@code ==}).
	 */
	private static final UUID BASE_ATTACK_DAMAGE = VanillaIds.DAMAGE;
	private static final UUID BASE_ATTACK_SPEED = VanillaIds.SPEED;
	private static final UUID REACH_UUID = UUID.fromString("5D6F0BA2-1186-46AC-B896-C61C5CEE99CC");

	private CSATools() {
	}

	public enum Kind {
		PICKAXE, AXE, SHOVEL, HOE, SWORD
	}

	/** Creates a tool. {@code reachBonus} adds block interaction range (rose quartz tools). */
	public static Item create(Kind kind, Tier tier, float damage, float attackSpeed, double reachBonus, ToolBehaviour behaviour) {
		Item.Properties props = new Item.Properties();
		Multimap<Attribute, AttributeModifier> attrs = attributes(tier, damage, attackSpeed, reachBonus);
		return switch (kind) {
			case PICKAXE -> new Pickaxe(tier, props, behaviour, attrs);
			case AXE -> new Axe(tier, props, behaviour, attrs);
			case SHOVEL -> new Shovel(tier, props, behaviour, attrs);
			case HOE -> new Hoe(tier, props, behaviour, attrs);
			case SWORD -> new Sword(tier, props, behaviour, attrs);
		};
	}

	public static Item create(Kind kind, Tier tier, float damage, float attackSpeed) {
		return create(kind, tier, damage, attackSpeed, 0, ToolBehaviour.NONE);
	}

	/** Same modifiers as the vanilla tool constructors (damage + tier bonus, speed), plus the optional reach bonus. */
	private static Multimap<Attribute, AttributeModifier> attributes(Tier tier, float damage, float attackSpeed, double reachBonus) {
		ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
		if (reachBonus != 0)
			// PORT: Forge ForgeMod.BLOCK_REACH -> reach-entity-attributes REACH (bonus added to the 4.5 / 5 block reach, same as Porting-Lib BLOCK_REACH)
			builder.put(ReachEntityAttributes.REACH, new AttributeModifier(REACH_UUID, "Tool modifier", reachBonus, AttributeModifier.Operation.ADDITION));
		builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE, "Tool modifier", damage + tier.getAttackDamageBonus(), AttributeModifier.Operation.ADDITION));
		builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED, "Tool modifier", attackSpeed, AttributeModifier.Operation.ADDITION));
		return builder.build();
	}

	// ---- one subclass per vanilla tool type, all delegating to the behaviour ----

	public static class Pickaxe extends PickaxeItem {
		private final ToolBehaviour behaviour;

		private final Multimap<Attribute, AttributeModifier> attrs;

		Pickaxe(Tier tier, Item.Properties props, ToolBehaviour behaviour, Multimap<Attribute, AttributeModifier> attrs) {
			super(tier, 0, 0f, props);
			this.behaviour = behaviour;
			this.attrs = attrs;
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
			return slot == EquipmentSlot.MAINHAND ? attrs : super.getDefaultAttributeModifiers(slot);
		}

		@Override
		public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			boolean result = super.mineBlock(stack, level, state, pos, miner);
			behaviour.onMineBlock(stack, level, pos, miner);
			return result;
		}

		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			boolean result = super.hurtEnemy(stack, target, attacker);
			behaviour.onHurtEnemy(stack, target, attacker);
			return result;
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
			super.appendHoverText(stack, tooltipLevel, list, flag);
			behaviour.appendTooltip(stack, list);
		}

		@Override
		public boolean isFoil(ItemStack stack) {
			return behaviour.isFoil(stack) || super.isFoil(stack);
		}
	}

	public static class Axe extends AxeItem {
		private final ToolBehaviour behaviour;

		private final Multimap<Attribute, AttributeModifier> attrs;

		Axe(Tier tier, Item.Properties props, ToolBehaviour behaviour, Multimap<Attribute, AttributeModifier> attrs) {
			super(tier, 0f, 0f, props);
			this.behaviour = behaviour;
			this.attrs = attrs;
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
			return slot == EquipmentSlot.MAINHAND ? attrs : super.getDefaultAttributeModifiers(slot);
		}

		@Override
		public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			boolean result = super.mineBlock(stack, level, state, pos, miner);
			behaviour.onMineBlock(stack, level, pos, miner);
			return result;
		}

		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			boolean result = super.hurtEnemy(stack, target, attacker);
			behaviour.onHurtEnemy(stack, target, attacker);
			return result;
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
			super.appendHoverText(stack, tooltipLevel, list, flag);
			behaviour.appendTooltip(stack, list);
		}

		@Override
		public boolean isFoil(ItemStack stack) {
			return behaviour.isFoil(stack) || super.isFoil(stack);
		}
	}

	public static class Shovel extends ShovelItem {
		private final ToolBehaviour behaviour;

		private final Multimap<Attribute, AttributeModifier> attrs;

		Shovel(Tier tier, Item.Properties props, ToolBehaviour behaviour, Multimap<Attribute, AttributeModifier> attrs) {
			super(tier, 0f, 0f, props);
			this.behaviour = behaviour;
			this.attrs = attrs;
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
			return slot == EquipmentSlot.MAINHAND ? attrs : super.getDefaultAttributeModifiers(slot);
		}

		@Override
		public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			boolean result = super.mineBlock(stack, level, state, pos, miner);
			behaviour.onMineBlock(stack, level, pos, miner);
			return result;
		}

		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			boolean result = super.hurtEnemy(stack, target, attacker);
			behaviour.onHurtEnemy(stack, target, attacker);
			return result;
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
			super.appendHoverText(stack, tooltipLevel, list, flag);
			behaviour.appendTooltip(stack, list);
		}

		@Override
		public boolean isFoil(ItemStack stack) {
			return behaviour.isFoil(stack) || super.isFoil(stack);
		}
	}

	public static class Hoe extends HoeItem {
		private final ToolBehaviour behaviour;

		private final Multimap<Attribute, AttributeModifier> attrs;

		Hoe(Tier tier, Item.Properties props, ToolBehaviour behaviour, Multimap<Attribute, AttributeModifier> attrs) {
			super(tier, 0, 0f, props);
			this.behaviour = behaviour;
			this.attrs = attrs;
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
			return slot == EquipmentSlot.MAINHAND ? attrs : super.getDefaultAttributeModifiers(slot);
		}

		@Override
		public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			boolean result = super.mineBlock(stack, level, state, pos, miner);
			behaviour.onMineBlock(stack, level, pos, miner);
			return result;
		}

		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			boolean result = super.hurtEnemy(stack, target, attacker);
			behaviour.onHurtEnemy(stack, target, attacker);
			return result;
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
			super.appendHoverText(stack, tooltipLevel, list, flag);
			behaviour.appendTooltip(stack, list);
		}

		@Override
		public boolean isFoil(ItemStack stack) {
			return behaviour.isFoil(stack) || super.isFoil(stack);
		}
	}

	public static class Sword extends SwordItem {
		private final ToolBehaviour behaviour;

		private final Multimap<Attribute, AttributeModifier> attrs;

		Sword(Tier tier, Item.Properties props, ToolBehaviour behaviour, Multimap<Attribute, AttributeModifier> attrs) {
			super(tier, 0, 0f, props);
			this.behaviour = behaviour;
			this.attrs = attrs;
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
			return slot == EquipmentSlot.MAINHAND ? attrs : super.getDefaultAttributeModifiers(slot);
		}

		@Override
		public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
			boolean result = super.mineBlock(stack, level, state, pos, miner);
			behaviour.onMineBlock(stack, level, pos, miner);
			return result;
		}

		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			boolean result = super.hurtEnemy(stack, target, attacker);
			behaviour.onHurtEnemy(stack, target, attacker);
			return result;
		}

		@Override
		public void appendHoverText(ItemStack stack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
			super.appendHoverText(stack, tooltipLevel, list, flag);
			behaviour.appendTooltip(stack, list);
		}

		@Override
		public boolean isFoil(ItemStack stack) {
			return behaviour.isFoil(stack) || super.isFoil(stack);
		}
	}

	/** Only here to read the protected vanilla ids. */
	private static final class VanillaIds extends Item {
		static final UUID DAMAGE = BASE_ATTACK_DAMAGE_UUID;
		static final UUID SPEED = BASE_ATTACK_SPEED_UUID;

		private VanillaIds() {
			super(new Item.Properties());
		}
	}
}
