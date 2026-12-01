package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;

import net.furtitwo.createstuffadditions.entity.VaultModuleEntity;
import net.furtitwo.createstuffadditions.entity.MagnetModuleEntity;
import net.furtitwo.createstuffadditions.entity.LiftedBlockEntity;
import net.furtitwo.createstuffadditions.entity.FlamethrowerPrEntity;
import net.furtitwo.createstuffadditions.entity.FlamethrowerPr2Entity;
import net.furtitwo.createstuffadditions.entity.FanModuleEntity;
import net.furtitwo.createstuffadditions.entity.DrillModuleEntity;
import net.furtitwo.createstuffadditions.entity.BrassDroneEntity;
import net.furtitwo.createstuffadditions.entity.BrassCubeREntity;
import net.furtitwo.createstuffadditions.util.RegistryEntry;

/**
 * Forge's setTrackingRange / setUpdateInterval map to trackRangeChunks / trackedUpdateRate (same units: chunks / ticks).
 * Forge's setShouldReceiveVelocityUpdates(true) is dropped: vanilla EntityType.trackDeltas() is already true for these types.
 */
public class CreateSaModEntities {
	public static final RegistryEntry<EntityType<BrassDroneEntity>> BRASS_DRONE = register("brass_drone",
			FabricEntityTypeBuilder.<BrassDroneEntity>create(MobCategory.MONSTER, BrassDroneEntity::new).trackRangeChunks(64).trackedUpdateRate(3).dimensions(EntityDimensions.scalable(0.8f, 0.5f)));
	public static final RegistryEntry<EntityType<DrillModuleEntity>> DRILL_MODULE = register("drill_module",
			FabricEntityTypeBuilder.<DrillModuleEntity>create(MobCategory.MISC, DrillModuleEntity::new).trackRangeChunks(64).trackedUpdateRate(3).dimensions(EntityDimensions.scalable(0.9f, 0.4f)));
	public static final RegistryEntry<EntityType<MagnetModuleEntity>> MAGNET_MODULE = register("magnet_module",
			FabricEntityTypeBuilder.<MagnetModuleEntity>create(MobCategory.MISC, MagnetModuleEntity::new).trackRangeChunks(64).trackedUpdateRate(3).dimensions(EntityDimensions.scalable(0.9f, 0.4f)));
	public static final RegistryEntry<EntityType<FanModuleEntity>> FAN_MODULE = register("fan_module",
			FabricEntityTypeBuilder.<FanModuleEntity>create(MobCategory.MISC, FanModuleEntity::new).trackRangeChunks(64).trackedUpdateRate(3).dimensions(EntityDimensions.scalable(0.9f, 0.4f)));
	public static final RegistryEntry<EntityType<VaultModuleEntity>> VAULT_MODULE = register("vault_module",
			FabricEntityTypeBuilder.<VaultModuleEntity>create(MobCategory.MISC, VaultModuleEntity::new).trackRangeChunks(64).trackedUpdateRate(3).dimensions(EntityDimensions.scalable(0.9f, 0.4f)));
	public static final RegistryEntry<EntityType<BrassCubeREntity>> BRASS_CUBE_R = register("brass_cube_r",
			FabricEntityTypeBuilder.<BrassCubeREntity>create(MobCategory.MISC, BrassCubeREntity::new).trackRangeChunks(64).trackedUpdateRate(3).fireImmune().dimensions(EntityDimensions.scalable(1f, 1f)));
	public static final RegistryEntry<EntityType<FlamethrowerPrEntity>> FLAMETHROWER_PR = register("flamethrower_pr",
			FabricEntityTypeBuilder.<FlamethrowerPrEntity>create(MobCategory.MISC, FlamethrowerPrEntity::new).trackRangeChunks(64).trackedUpdateRate(1).dimensions(EntityDimensions.scalable(0.5f, 0.5f)));
	public static final RegistryEntry<EntityType<FlamethrowerPr2Entity>> FLAMETHROWER_PR_2 = register("flamethrower_pr_2",
			FabricEntityTypeBuilder.<FlamethrowerPr2Entity>create(MobCategory.MISC, FlamethrowerPr2Entity::new).trackRangeChunks(64).trackedUpdateRate(1).dimensions(EntityDimensions.scalable(0.5f, 0.5f)));
	public static final RegistryEntry<EntityType<LiftedBlockEntity>> LIFTED_BLOCK = register("lifted_block",
			FabricEntityTypeBuilder.<LiftedBlockEntity>create(MobCategory.MONSTER, LiftedBlockEntity::new).trackRangeChunks(64).trackedUpdateRate(3).fireImmune().dimensions(EntityDimensions.scalable(0.9f, 0.9f)));

	/**
	 * Fabric's builder creates the type directly: vanilla's {@code EntityType.Builder#build(String)} looks up a data fixer
	 * for the id and logs "No data fixer registered" for every mod entity.
	 */
	private static <T extends Entity> RegistryEntry<EntityType<T>> register(String registryname, FabricEntityTypeBuilder<T> entityTypeBuilder) {
		return RegistryEntry.register(BuiltInRegistries.ENTITY_TYPE, registryname, entityTypeBuilder::build);
	}

	/** Forces class loading (registration) and registers default attributes (was EntityAttributeCreationEvent). */
	public static void init() {
		FabricDefaultAttributeRegistry.register(BRASS_DRONE.get(), BrassDroneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(DRILL_MODULE.get(), DrillModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(MAGNET_MODULE.get(), MagnetModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(FAN_MODULE.get(), FanModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(VAULT_MODULE.get(), VaultModuleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(BRASS_CUBE_R.get(), BrassCubeREntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LIFTED_BLOCK.get(), LiftedBlockEntity.createAttributes());
	}
}
