package net.furtitwo.createstuffadditions.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.furtitwo.createstuffadditions.network.BulkInsertMessage;

/** Tracks the CTRL key on the client and tells the server when it changes (also while an inventory is open). */
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class BulkInsertClient {
	private static boolean held;

	private BulkInsertClient() {
	}

	public static boolean isHeld() {
		return Screen.hasControlDown();
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		if (Minecraft.getInstance().getConnection() == null) {
			held = false;
			return;
		}
		boolean now = Screen.hasControlDown();
		if (now != held) {
			held = now;
			CreateSaMod.PACKET_HANDLER.sendToServer(new BulkInsertMessage(now));
		}
	}
}
