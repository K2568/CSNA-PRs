package net.furtitwo.createstuffadditions.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import net.furtitwo.createstuffadditions.network.BulkInsertMessage;

/** Tracks the CTRL key on the client and tells the server when it changes (also while an inventory is open). */
public final class BulkInsertClient {
	private static boolean held;

	private BulkInsertClient() {
	}

	public static boolean isHeld() {
		return Screen.hasControlDown();
	}

	/** Called from the ClientModInitializer (replaces the ClientTickEvent END listener). */
	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(BulkInsertClient::onClientTick);
	}

	private static void onClientTick(Minecraft minecraft) {
		if (minecraft.getConnection() == null) {
			held = false;
			return;
		}
		boolean now = Screen.hasControlDown();
		if (now != held) {
			held = now;
			CreateSaClientNetwork.sendToServer(BulkInsertMessage.ID, new BulkInsertMessage(now).toBuf());
		}
	}
}
