package net.furtitwo.createstuffadditions.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Fabric replacement for Forge's {@code Entity.getPersistentData()} on the mod's own entities (drone, cube, modules).
 * PORT: single store = Porting-Lib's {@code getCustomData()} (interface injected on every Entity, saved by Porting-Lib
 * under the same "ForgeData" key Forge used, so entities from existing worlds keep their data). The logic code
 * (DroneCommon#persistentData) and the renderers ({@code entity.getPersistentData()}) both read and write that store.
 */
public interface PersistentDataHolder {
	default CompoundTag getPersistentData() {
		return ((Entity) this).getCustomData();
	}

	/** Persistent data of the entity (Porting-Lib custom data, the Forge getPersistentData() equivalent). */
	static CompoundTag of(Entity entity) {
		return entity.getCustomData();
	}
}
