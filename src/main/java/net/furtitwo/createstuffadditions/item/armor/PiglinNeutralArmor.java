package net.furtitwo.createstuffadditions.item.armor;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * PORT: replaces Forge {@code IForgeItem#makesPiglinsNeutral}, which Fabric never calls.
 * Read by {@code mixins.items.PiglinAiMixin} on every worn armour piece: any piece returning true makes piglins neutral,
 * like Forge's {@code PiglinAi#isWearingGold} patch. (Porting-Lib's {@code PiglinsNeutralItem} is not used because its
 * mixin lets the last worn piece win, so a non-neutral piece could cancel gold or brass worn in another slot.)
 */
public interface PiglinNeutralArmor {
	boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer);
}
