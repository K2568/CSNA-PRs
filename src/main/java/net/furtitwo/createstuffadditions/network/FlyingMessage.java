package net.furtitwo.createstuffadditions.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;

import net.furtitwo.createstuffadditions.logic.control.KeyActions;
import net.furtitwo.createstuffadditions.CreateSaMod;

/** Client to server: the flight key was pressed (type 0) or released (type 1). */
public class FlyingMessage {
	public static final ResourceLocation ID = new ResourceLocation(CreateSaMod.MODID, "flying");

	private final int eventType, pressedms;

	public FlyingMessage(int eventType, int pressedms) {
		this.eventType = eventType;
		this.pressedms = pressedms;
	}

	public FlyingMessage(FriendlyByteBuf buffer) {
		this(buffer.readInt(), buffer.readInt());
	}

	public static void buffer(FlyingMessage message, FriendlyByteBuf buffer) {
		buffer.writeInt(message.eventType);
		buffer.writeInt(message.pressedms);
	}

	public FriendlyByteBuf toBuf() {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buffer(this, buf);
		return buf;
	}

	public static void pressAction(Player entity, int type, int pressedms) {
		if (entity == null)
			return;
		Level world = entity.level();
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(entity.blockPosition()))
			return;
		if (type == 0)
			KeyActions.onFlyKey(entity, true);
		if (type == 1)
			KeyActions.onFlyKey(entity, false);
	}

	/** Common side (onInitialize). The Fabric handler runs on the network thread: decode there, act on the server thread. */
	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ID, (server, player, handler, buf, responseSender) -> {
			FlyingMessage message = new FlyingMessage(buf);
			server.execute(() -> pressAction(player, message.eventType, message.pressedms));
		});
	}
}
