
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;

import net.furtitwo.createstuffadditions.CreateSaMod;

public class CreateSaModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, CreateSaMod.MODID);
	public static final RegistryObject<SoundEvent> STEAM_NOISE = REGISTRY.register("steam_noise", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("create_sa", "steam_noise")));
	public static final RegistryObject<SoundEvent> COGS_SOUND = REGISTRY.register("cogs_sound", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("create_sa", "cogs_sound")));
}
