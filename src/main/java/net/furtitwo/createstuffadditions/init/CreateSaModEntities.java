
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.Registries;

import net.furtitwo.createstuffadditions.entity.VaultModuleEntity;
import net.furtitwo.createstuffadditions.entity.MagnetModuleEntity;
import net.furtitwo.createstuffadditions.entity.LiftedBlockEntity;
import net.furtitwo.createstuffadditions.entity.FlamethrowerPrEntity;
import net.furtitwo.createstuffadditions.entity.FlamethrowerPr2Entity;
import net.furtitwo.createstuffadditions.entity.FanModuleEntity;
import net.furtitwo.createstuffadditions.entity.DrillModuleEntity;
import net.furtitwo.createstuffadditions.entity.BrassDroneEntity;
import net.furtitwo.createstuffadditions.entity.BrassCubeREntity;
import net.furtitwo.createstuffadditions.CreateSaMod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class CreateSaModEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, CreateSaMod.MODID);
	public static final RegistryObject<EntityType<BrassDroneEntity>> BRASS_DRONE = register("brass_drone",
			EntityType.Builder.<BrassDroneEntity>of(BrassDroneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.8f, 0.5f));
	public static final RegistryObject<EntityType<DrillModuleEntity>> DRILL_MODULE = register("drill_module",
			EntityType.Builder.<DrillModuleEntity>of(DrillModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryObject<EntityType<MagnetModuleEntity>> MAGNET_MODULE = register("magnet_module",
			EntityType.Builder.<MagnetModuleEntity>of(MagnetModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryObject<EntityType<FanModuleEntity>> FAN_MODULE = register("fan_module",
			EntityType.Builder.<FanModuleEntity>of(FanModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryObject<EntityType<VaultModuleEntity>> VAULT_MODULE = register("vault_module",
			EntityType.Builder.<VaultModuleEntity>of(VaultModuleEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.9f, 0.4f));
	public static final RegistryObject<EntityType<BrassCubeREntity>> BRASS_CUBE_R = register("brass_cube_r",
			EntityType.Builder.<BrassCubeREntity>of(BrassCubeREntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune().sized(1f, 1f));
	public static final RegistryObject<EntityType<FlamethrowerPrEntity>> FLAMETHROWER_PR = register("flamethrower_pr",
			EntityType.Builder.<FlamethrowerPrEntity>of(FlamethrowerPrEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5f, 0.5f));
	public static final RegistryObject<EntityType<FlamethrowerPr2Entity>> FLAMETHROWER_PR_2 = register("flamethrower_pr_2",
			EntityType.Builder.<FlamethrowerPr2Entity>of(FlamethrowerPr2Entity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5f, 0.5f));
	public static final RegistryObject<EntityType<LiftedBlockEntity>> LIFTED_BLOCK = register("lifted_block",
			EntityType.Builder.<LiftedBlockEntity>of(LiftedBlockEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune().sized(0.9f, 0.9f));

	// Start of user code block custom entities
	// End of user code block custom entities
	private static <T extends Entity> RegistryObject<EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(BRASS_DRONE.get(), BrassDroneEntity.createAttributes().build());
		event.put(DRILL_MODULE.get(), DrillModuleEntity.createAttributes().build());
		event.put(MAGNET_MODULE.get(), MagnetModuleEntity.createAttributes().build());
		event.put(FAN_MODULE.get(), FanModuleEntity.createAttributes().build());
		event.put(VAULT_MODULE.get(), VaultModuleEntity.createAttributes().build());
		event.put(BRASS_CUBE_R.get(), BrassCubeREntity.createAttributes().build());
		event.put(LIFTED_BLOCK.get(), LiftedBlockEntity.createAttributes().build());
	}
}
