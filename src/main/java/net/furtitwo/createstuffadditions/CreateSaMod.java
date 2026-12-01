package net.furtitwo.createstuffadditions;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.furtitwo.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.util.Tuple;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;

import net.furtitwo.createstuffadditions.compat.curios.Curios;
import net.furtitwo.createstuffadditions.init.CreateSaModTabs;
import net.furtitwo.createstuffadditions.init.CreateSaModSounds;
import net.furtitwo.createstuffadditions.init.CreateSaModParticleTypes;
import net.furtitwo.createstuffadditions.init.CreateSaModMenus;
import net.furtitwo.createstuffadditions.init.CreateSaModItems;
import net.furtitwo.createstuffadditions.init.CreateSaModEntities;
import net.furtitwo.createstuffadditions.init.CreateSaModEnchantments;
import net.furtitwo.createstuffadditions.init.CreateSaModBlocks;

import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.BiConsumer;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

@Mod("create_sa")
public class CreateSaMod {
	public static final Logger LOGGER = LogManager.getLogger(CreateSaMod.class);
	public static final String MODID = "create_sa";

	public CreateSaMod() {
		MinecraftForge.EVENT_BUS.register(this);
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CreateSaConfigConfiguration.SPEC, "create-stuff-additions.toml");
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		CreateSaModSounds.REGISTRY.register(modEventBus);
		CreateSaModBlocks.REGISTRY.register(modEventBus);

		CreateSaModItems.REGISTRY.register(modEventBus);
		CreateSaModEntities.REGISTRY.register(modEventBus);
		CreateSaModEnchantments.REGISTRY.register(modEventBus);
		CreateSaModTabs.REGISTRY.register(modEventBus);

		CreateSaModMenus.REGISTRY.register(modEventBus);
		CreateSaModParticleTypes.REGISTRY.register(modEventBus);
		Curios.init(modEventBus);
		if (FMLEnvironment.dist.isClient())
			net.furtitwo.createstuffadditions.client.CreateSaClient.init();
	}

	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(new ResourceLocation(MODID, MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	private static int messageID = 0;

	public static <T> void addNetworkMessage(Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer) {
		PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
		messageID++;
	}

	private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

	public static void queueServerWork(int tick, Runnable action) {
		if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
			workQueue.add(new Tuple<>(action, tick));
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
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
