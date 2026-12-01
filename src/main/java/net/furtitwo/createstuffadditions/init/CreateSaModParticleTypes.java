package net.furtitwo.createstuffadditions.init;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import net.furtitwo.createstuffadditions.util.RegistryEntry;

public class CreateSaModParticleTypes {
	// SimpleParticleType's constructor is protected outside Forge's AT: FabricParticleTypes.simple(false) is the equivalent of new SimpleParticleType(false)
	public static final RegistryEntry<SimpleParticleType> WATER_CLOUD = RegistryEntry.register(BuiltInRegistries.PARTICLE_TYPE, "water_cloud", () -> FabricParticleTypes.simple(false));
	public static final RegistryEntry<SimpleParticleType> STEAM_CLOUD = RegistryEntry.register(BuiltInRegistries.PARTICLE_TYPE, "steam_cloud", () -> FabricParticleTypes.simple(false));

	/** Forces class loading (and so registration) from {@code CreateSaMod.onInitialize()}. */
	public static void init() {
	}
}
