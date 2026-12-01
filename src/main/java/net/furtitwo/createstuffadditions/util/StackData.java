package net.furtitwo.createstuffadditions.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * The item's custom NBT. The 1.21 version keeps the same keys in the {@code minecraft:custom_data} component;
 * on 1.20.1 they live directly in the stack's tag (which is where the old 1.20 releases stored them too).
 */
public final class StackData {
	private StackData() {
	}

	/** A copy of the stack's tag (empty when it has none). Never attaches a tag to the stack. */
	public static CompoundTag read(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag == null ? new CompoundTag() : tag.copy();
	}

	public static boolean has(ItemStack stack) {
		return stack.getTag() != null;
	}

	/** Edits the stack's tag in place, creating it if needed. */
	public static void update(ItemStack stack, Consumer<CompoundTag> edit) {
		edit.accept(stack.getOrCreateTag());
	}
}
