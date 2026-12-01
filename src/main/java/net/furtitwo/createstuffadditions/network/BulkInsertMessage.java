package net.furtitwo.createstuffadditions.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import net.furtitwo.createstuffadditions.CreateSaMod;
import net.furtitwo.createstuffadditions.fuel.BulkInsert;

/** Client to server: the CTRL key (insert the whole stack when refuelling) was pressed or released. */
@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public record BulkInsertMessage(boolean held) implements CustomPacketPayload {
	public static final Type<BulkInsertMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateSaMod.MODID, "bulk_insert_key"));
	public static final StreamCodec<RegistryFriendlyByteBuf, BulkInsertMessage> STREAM_CODEC = ByteBufCodecs.BOOL.map(BulkInsertMessage::new, BulkInsertMessage::held).cast();

	@Override
	public Type<BulkInsertMessage> type() {
		return TYPE;
	}

	public static void handleData(BulkInsertMessage message, IPayloadContext context) {
		if (context.flow() == PacketFlow.SERVERBOUND)
			context.enqueueWork(() -> BulkInsert.setHeld(context.player(), message.held()));
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		CreateSaMod.addNetworkMessage(TYPE, STREAM_CODEC, BulkInsertMessage::handleData);
	}
}
