package net.furtitwo.createstuffadditions.entity;

import net.furtitwo.createstuffadditions.world.inventory.ModuleInventory;

/**
 * Drone module entity holding an inventory. Replaces the Forge {@code ITEM_HANDLER} entity capability
 * (the first slots of the combined wrapper were this inventory, which is all the menus and the module logic used).
 * PORT: the hands/armor part of the old combined wrapper was never read by the mod and is not exposed;
 * no external (Transfer API) access is registered for these entities.
 */
public interface InventoryModuleEntity {
	ModuleInventory getModuleInventory();
}
