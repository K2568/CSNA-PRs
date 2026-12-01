package net.furtitwo.createstuffadditions.network;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.FriendlyByteBuf;

import net.furtitwo.createstuffadditions.logic.control.KeyActions;
import net.furtitwo.createstuffadditions.CreateSaMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class FlyingMessage {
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

	public static void handler(FlyingMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		context.enqueueWork(() -> {
			if (context.getSender() != null)
				pressAction(context.getSender(), message.eventType, message.pressedms);
		});
		context.setPacketHandled(true);
	}

	public static void pressAction(Player entity, int type, int pressedms) {
		Level world = entity.level();
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(entity.blockPosition()))
			return;
		if (type == 0)
			KeyActions.onFlyKey(entity, true);
		if (type == 1)
			KeyActions.onFlyKey(entity, false);
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		CreateSaMod.addNetworkMessage(FlyingMessage.class, FlyingMessage::buffer, FlyingMessage::new, FlyingMessage::handler);
	}
}
