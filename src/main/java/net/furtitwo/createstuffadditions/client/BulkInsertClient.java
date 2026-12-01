package net.furtitwo.createstuffadditions.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import net.furtitwo.createstuffadditions.network.BulkInsertMessage;

/** Tracks the CTRL key on the client and tells the server when it changes (also while an inventory is open). */
@EventBusSubscriber(Dist.CLIENT)
public final class BulkInsertClient {
	private static boolean held;

	private BulkInsertClient() {
	}

	public static boolean isHeld() {
		return Screen.hasControlDown();
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		if (Minecraft.getInstance().getConnection() == null) {
			held = false;
			return;
		}
		boolean now = Screen.hasControlDown();
		if (now != held) {
			held = now;
			PacketDistributor.sendToServer(new BulkInsertMessage(now));
		}
	}
}
