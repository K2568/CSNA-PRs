package net.furtitwo.createstuffadditions.util;

import java.util.function.Supplier;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Fabric replacement for Forge's {@code RegistryObject}: registers the object immediately in the vanilla
 * registry and keeps the {@code .get()} / {@code .getId()} / {@code .getKey()} call sites of the Forge code unchanged.
 * Registration happens when the owning init class is loaded, so each init class must be touched from
 * {@code CreateSaMod.onInitialize()} (in dependency order: sounds, blocks, items, entities...).
 */
public final class RegistryEntry<T> implements Supplier<T> {
	private final ResourceKey<T> key;
	private final T value;

	private RegistryEntry(ResourceKey<T> key, T value) {
		this.key = key;
		this.value = value;
	}

	/** Registers {@code factory.get()} under {@code create_sa:name} right away. */
	public static <R, T extends R> RegistryEntry<T> register(Registry<R> registry, String name, Supplier<T> factory) {
		return register(registry, new ResourceLocation(CreateSaMod.MODID, name), factory);
	}

	@SuppressWarnings("unchecked")
	public static <R, T extends R> RegistryEntry<T> register(Registry<R> registry, ResourceLocation id, Supplier<T> factory) {
		T value = Registry.register(registry, id, factory.get());
		ResourceKey<T> key = (ResourceKey<T>) (ResourceKey<?>) ResourceKey.create(registry.key(), id);
		return new RegistryEntry<>(key, value);
	}

	@Override
	public T get() {
		return value;
	}

	public ResourceLocation getId() {
		return key.location();
	}

	public ResourceKey<T> getKey() {
		return key;
	}

	public boolean isPresent() {
		return true;
	}
}
