package net.furtitwo.createstuffadditions.world.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric replacement for Forge's {@code ItemStackHandler} used by the drone modules: a plain vanilla container
 * (64 per slot) that reads and writes the same NBT layout as {@code ItemStackHandler.serializeNBT()}
 * ("Items" list of stacks with a "Slot" int, plus "Size"), so module inventories from existing worlds load as before.
 */
public class ModuleInventory extends SimpleContainer {
	public ModuleInventory(int size) {
		super(size);
	}

	public CompoundTag serializeNBT() {
		ListTag items = new ListTag();
		for (int slot = 0; slot < getContainerSize(); slot++) {
			ItemStack stack = getItem(slot);
			if (!stack.isEmpty()) {
				CompoundTag itemTag = new CompoundTag();
				itemTag.putInt("Slot", slot);
				stack.save(itemTag);
				items.add(itemTag);
			}
		}
		CompoundTag nbt = new CompoundTag();
		nbt.put("Items", items);
		nbt.putInt("Size", getContainerSize());
		return nbt;
	}

	/** The container size is fixed: slots saved beyond it (a "Size" larger than this inventory) are ignored. */
	public void deserializeNBT(CompoundTag nbt) {
		clearContent();
		ListTag items = nbt.getList("Items", Tag.TAG_COMPOUND);
		for (int i = 0; i < items.size(); i++) {
			CompoundTag itemTag = items.getCompound(i);
			int slot = itemTag.getInt("Slot");
			if (slot >= 0 && slot < getContainerSize())
				setItem(slot, ItemStack.of(itemTag));
		}
	}
}
