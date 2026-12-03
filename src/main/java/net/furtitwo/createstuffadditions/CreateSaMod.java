package net.furtitwo.createstuffadditions;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraftforge.fml.config.ModConfig;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tuple;

import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.furtitwo.createstuffadditions.init.CreateSaModTabs;
import net.furtitwo.createstuffadditions.init.CreateSaModSounds;
import net.furtitwo.createstuffadditions.init.CreateSaModParticleTypes;
import net.furtitwo.createstuffadditions.init.CreateSaModMenus;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;
import net.furtitwo.createstuffadditions.init.CreateSaModEntities;
import net.furtitwo.createstuffadditions.init.CreateSaModEnchantments;
import net.furtitwo.createstuffadditions.init.CreateSaModBlocks;
import net.furtitwo.createstuffadditions.init.ModCapabilities;
import net.furtitwo.createstuffadditions.compat.BackSlot;
import net.furtitwo.createstuffadditions.fuel.BulkInsert;
import net.furtitwo.createstuffadditions.logic.armor.NetheriteFireImmunity;
import net.furtitwo.createstuffadditions.logic.armor.SlimeArmor;
import net.furtitwo.createstuffadditions.logic.event.ConfigSync;
import net.furtitwo.createstuffadditions.logic.event.DevPlayerDrops;
import net.furtitwo.createstuffadditions.network.BulkInsertMessage;
import net.furtitwo.createstuffadditions.network.CreateSaModVariables;
import net.furtitwo.createstuffadditions.network.DecreaseReachMessage;
import net.furtitwo.createstuffadditions.network.FlyingMessage;
import net.furtitwo.createstuffadditions.network.IncreaseReachMessage;

import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

/**
 * Fabric main entrypoint (was the Forge {@code @Mod("create_sa")} class).
 * The Forge SimpleChannel ({@code PACKET_HANDLER} / {@code addNetworkMessage}) is gone: packets are registered by
 * the mod's network class (Fabric Networking API). Client setup is done by the {@code client} entrypoint
 * ({@code client.CreateSaClient}), no longer called from here.
 */
public class CreateSaMod implements ModInitializer {
	public static final Logger LOGGER = LogManager.getLogger(CreateSaMod.class);
	public static final String MODID = "create_sa";

	@Nullable
	private static MinecraftServer server;

	@Override
	public void onInitialize() {
		ForgeConfigRegistry.INSTANCE.register(MODID, ModConfig.Type.COMMON, CreateSaConfigConfiguration.SPEC, "create-stuff-additions.toml");

		// Registration happens when each init class is loaded (RegistryEntry registers immediately): keep this order.
		CreateSaModSounds.init();
		CreateSaModBlocks.init();
		CreateSaModItems.init();
		CreateSaModEntities.init();
		CreateSaModEnchantments.init();
		CreateSaModTabs.init();
		CreateSaModMenus.init();
		CreateSaModParticleTypes.init();

		// Other units hook in here (network payloads, Accessories compat, item fluid storages, events...).

		// Network: C2S payload types + server receivers (common side, before any client receiver)
		FlyingMessage.register();
		IncreaseReachMessage.register();
		DecreaseReachMessage.register();
		BulkInsertMessage.register();
		CreateSaModVariables.init();

		// Item fluid storages (FluidStorage.ITEM): iterates BuiltInRegistries.ITEM, items must be registered
		ModCapabilities.register();

		// Server events
		BulkInsert.init();
		NetheriteFireImmunity.register();
		SlimeArmor.register();
		ConfigSync.register();
		DevPlayerDrops.register();

		// Optional back slot compat, Accessories and/or Trinkets (was Curios), after item registration
		BackSlot.init();

		ServerLifecycleEvents.SERVER_STARTING.register(s -> server = s);
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
			server = null;
			workQueue.clear();
		});
		ServerTickEvents.END_SERVER_TICK.register(s -> tick());
	}

	/** Replacement for Forge's {@code ServerLifecycleHooks.getCurrentServer()}; null when no server is running. */
	@Nullable
	public static MinecraftServer getServer() {
		return server;
	}

	private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

	/** Runs {@code action} after {@code tick} server ticks. Ignored when not called on the server thread (as on Forge). */
	public static void queueServerWork(int tick, Runnable action) {
		MinecraftServer current = server;
		if (current != null && current.isSameThread())
			workQueue.add(new Tuple<>(action, tick));
	}

	private static void tick() {
		List<Tuple<Runnable, Integer>> actions = new ArrayList<>();
		workQueue.forEach(work -> {
			work.setB(work.getB() - 1);
			if (work.getB() == 0)
				actions.add(work);
		});
		actions.forEach(e -> e.getA().run());
		workQueue.removeAll(actions);
	}
}
