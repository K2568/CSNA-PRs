
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.furtitwo.createstuffadditions.client.particle.WaterCloudParticle;
import net.furtitwo.createstuffadditions.client.particle.SteamCloudParticle;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CreateSaModParticles {
	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(CreateSaModParticleTypes.WATER_CLOUD.get(), WaterCloudParticle::provider);
		event.registerSpriteSet(CreateSaModParticleTypes.STEAM_CLOUD.get(), SteamCloudParticle::provider);
	}
}
