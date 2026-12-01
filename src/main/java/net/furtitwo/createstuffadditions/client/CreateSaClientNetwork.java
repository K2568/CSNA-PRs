package net.furtitwo.createstuffadditions.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import net.furtitwo.createstuffadditions.network.CreateSaModVariables;

/** Client half of the mod networking (replaces the Forge SimpleChannel on the client). */
public final class CreateSaClientNetwork {
	private CreateSaClientNetwork() {
	}

	/** Called from the ClientModInitializer: S2C receivers. */
	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(CreateSaModVariables.SavedDataSyncMessage.ID, (client, handler, buf, responseSender) -> {
			// the buffer is released once this handler returns (network thread): decode now, apply on the client thread
			CreateSaModVariables.SavedDataSyncMessage message = new CreateSaModVariables.SavedDataSyncMessage(buf);
			client.execute(message::applyOnClient);
		});
	}

	/** Replaces {@code PACKET_HANDLER.sendToServer}: does nothing when not connected or when the server lacks the channel. */
	public static void sendToServer(ResourceLocation id, FriendlyByteBuf buf) {
		if (ClientPlayNetworking.canSend(id))
			ClientPlayNetworking.send(id, buf);
	}
}
