package net.furtitwo.createstuffadditions.fuel;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.world.entity.player.Player;

import net.furtitwo.createstuffadditions.client.BulkInsertClient;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Whether a player holds CTRL, so a right-click refuel inserts the whole cursor stack instead of one item.
 * The client reads its keyboard directly and sends changes to the server ({@code BulkInsertMessage}),
 * since inventory clicks are simulated on both sides and must agree.
 */
public final class BulkInsert {
	private static final Set<UUID> SERVER_HELD = ConcurrentHashMap.newKeySet();

	private BulkInsert() {
	}

	/** PORT: replaces the Forge {@code PlayerLoggedOutEvent} subscriber. Call once from {@code CreateSaMod.onInitialize()}. */
	public static void init() {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SERVER_HELD.remove(handler.getPlayer().getUUID()));
	}

	public static boolean isHeld(Player player) {
		if (player.level().isClientSide())
			return BulkInsertClient.isHeld();
		return SERVER_HELD.contains(player.getUUID());
	}

	/** Server side, from the client's message. */
	public static void setHeld(Player player, boolean held) {
		if (held)
			SERVER_HELD.add(player.getUUID());
		else
			SERVER_HELD.remove(player.getUUID());
	}
}
