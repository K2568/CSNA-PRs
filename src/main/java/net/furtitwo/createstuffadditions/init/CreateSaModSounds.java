package net.furtitwo.createstuffadditions.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import net.furtitwo.createstuffadditions.util.RegistryEntry;

public class CreateSaModSounds {
	public static final RegistryEntry<SoundEvent> STEAM_NOISE = RegistryEntry.register(BuiltInRegistries.SOUND_EVENT, "steam_noise", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("create_sa", "steam_noise")));
	public static final RegistryEntry<SoundEvent> COGS_SOUND = RegistryEntry.register(BuiltInRegistries.SOUND_EVENT, "cogs_sound", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("create_sa", "cogs_sound")));

	/** Forces class loading (and so registration) from {@code CreateSaMod.onInitialize()}. */
	public static void init() {
	}
}
