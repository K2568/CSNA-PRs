package net.furtitwo.createstuffadditions.network;

import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;

import net.furtitwo.createstuffadditions.CreateSaMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class CreateSaModVariables {
	public static double db_y = 0;
	public static double db_z = 0;
	public static double db_x = 0;

	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		CreateSaMod.addNetworkMessage(SavedDataSyncMessage.class, SavedDataSyncMessage::buffer, SavedDataSyncMessage::new, SavedDataSyncMessage::handler);
	}

	@Mod.EventBusSubscriber
	public static class EventBusVariableHandlers {
		@SubscribeEvent
		public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
			if (event.getEntity() instanceof ServerPlayer player) {
				SavedData mapdata = MapVariables.get(event.getEntity().level());
				SavedData worlddata = WorldVariables.get(event.getEntity().level());
				if (mapdata != null)
					CreateSaMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), new SavedDataSyncMessage(0, mapdata));
				if (worlddata != null)
					CreateSaMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), new SavedDataSyncMessage(1, worlddata));
			}
		}

		@SubscribeEvent
		public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (event.getEntity() instanceof ServerPlayer player) {
				SavedData worlddata = WorldVariables.get(event.getEntity().level());
				if (worlddata != null)
					CreateSaMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), new SavedDataSyncMessage(1, worlddata));
			}
		}
	}

	public static class WorldVariables extends SavedData {
		public static final String DATA_NAME = "create_sa_worldvars";

		public static WorldVariables load(CompoundTag tag) {
			WorldVariables data = new WorldVariables();
			data.read(tag);
			return data;
		}

		public void read(CompoundTag nbt) {
		}

		@Override
		public CompoundTag save(CompoundTag nbt) {
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof ServerLevel level)
				CreateSaMod.PACKET_HANDLER.send(PacketDistributor.DIMENSION.with(level::dimension), new SavedDataSyncMessage(1, this));
		}

		static WorldVariables clientSide = new WorldVariables();

		public static WorldVariables get(LevelAccessor world) {
			if (world instanceof ServerLevel level) {
				return level.getDataStorage().computeIfAbsent(WorldVariables::load, WorldVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class MapVariables extends SavedData {
		public static final String DATA_NAME = "create_sa_mapvars";
		public boolean CsaFlying = false;
		public double brassJetpackMaxHeight = 28.0;
		public double andesiteJetpackMaxHeight = 18.0;
		public double copperJetpackMaxHeight = 18.0;
		public double netheriteJetpackMaxHeight = 28.0;
		public boolean enableAboveCloudEnchant = false;
		public double brassJetpackSpeed = 0.06;
		public double andesiteJetpackSpeed = 0.08;
		public double copperJetpackSpeed = 0.02;
		public double netheriteJetpackSpeed = 0.08;
		public double grapplinWhiskSpeed = 0.2;
		public double gadgetCapacity = 1600.0;
		public double smallTankCapacity = 800.0;
		public double mediumTankCapacity = 1600.0;
		public double largeTankCapacity = 3200.0;
		public boolean enableDiggingEnchant = true;
		public boolean enableImpactEnchant = true;
		public boolean enableGravityGunEnchant = true;
		public boolean enableHellfireEnchant = true;
		public boolean enableDrillDroneModule = true;
		public boolean enableFanDroneModule = true;
		public boolean enableMagnetDroneModule = true;
		public boolean enableVaultDroneModule = true;
		public boolean MagnetModuleBlockLimitation = false;
		public boolean enableChunkEaterEnchant = false;

		public static MapVariables load(CompoundTag tag) {
			MapVariables data = new MapVariables();
			data.read(tag);
			return data;
		}

		public void read(CompoundTag nbt) {
			CsaFlying = nbt.getBoolean("CsaFlying");
			brassJetpackMaxHeight = nbt.getDouble("brassJetpackMaxHeight");
			andesiteJetpackMaxHeight = nbt.getDouble("andesiteJetpackMaxHeight");
			copperJetpackMaxHeight = nbt.getDouble("copperJetpackMaxHeight");
			netheriteJetpackMaxHeight = nbt.getDouble("netheriteJetpackMaxHeight");
			enableAboveCloudEnchant = nbt.getBoolean("enableAboveCloudEnchant");
			brassJetpackSpeed = nbt.getDouble("brassJetpackSpeed");
			andesiteJetpackSpeed = nbt.getDouble("andesiteJetpackSpeed");
			copperJetpackSpeed = nbt.getDouble("copperJetpackSpeed");
			netheriteJetpackSpeed = nbt.getDouble("netheriteJetpackSpeed");
			grapplinWhiskSpeed = nbt.getDouble("grapplinWhiskSpeed");
			gadgetCapacity = nbt.getDouble("gadgetCapacity");
			smallTankCapacity = nbt.getDouble("smallTankCapacity");
			mediumTankCapacity = nbt.getDouble("mediumTankCapacity");
			largeTankCapacity = nbt.getDouble("largeTankCapacity");
			enableDiggingEnchant = nbt.getBoolean("enableDiggingEnchant");
			enableImpactEnchant = nbt.getBoolean("enableImpactEnchant");
			enableGravityGunEnchant = nbt.getBoolean("enableGravityGunEnchant");
			enableHellfireEnchant = nbt.getBoolean("enableHellfireEnchant");
			enableDrillDroneModule = nbt.getBoolean("enableDrillDroneModule");
			enableFanDroneModule = nbt.getBoolean("enableFanDroneModule");
			enableMagnetDroneModule = nbt.getBoolean("enableMagnetDroneModule");
			enableVaultDroneModule = nbt.getBoolean("enableVaultDroneModule");
			MagnetModuleBlockLimitation = nbt.getBoolean("MagnetModuleBlockLimitation");
			enableChunkEaterEnchant = nbt.getBoolean("enableChunkEaterEnchant");
		}

		@Override
		public CompoundTag save(CompoundTag nbt) {
			nbt.putBoolean("CsaFlying", CsaFlying);
			nbt.putDouble("brassJetpackMaxHeight", brassJetpackMaxHeight);
			nbt.putDouble("andesiteJetpackMaxHeight", andesiteJetpackMaxHeight);
			nbt.putDouble("copperJetpackMaxHeight", copperJetpackMaxHeight);
			nbt.putDouble("netheriteJetpackMaxHeight", netheriteJetpackMaxHeight);
			nbt.putBoolean("enableAboveCloudEnchant", enableAboveCloudEnchant);
			nbt.putDouble("brassJetpackSpeed", brassJetpackSpeed);
			nbt.putDouble("andesiteJetpackSpeed", andesiteJetpackSpeed);
			nbt.putDouble("copperJetpackSpeed", copperJetpackSpeed);
			nbt.putDouble("netheriteJetpackSpeed", netheriteJetpackSpeed);
			nbt.putDouble("grapplinWhiskSpeed", grapplinWhiskSpeed);
			nbt.putDouble("gadgetCapacity", gadgetCapacity);
			nbt.putDouble("smallTankCapacity", smallTankCapacity);
			nbt.putDouble("mediumTankCapacity", mediumTankCapacity);
			nbt.putDouble("largeTankCapacity", largeTankCapacity);
			nbt.putBoolean("enableDiggingEnchant", enableDiggingEnchant);
			nbt.putBoolean("enableImpactEnchant", enableImpactEnchant);
			nbt.putBoolean("enableGravityGunEnchant", enableGravityGunEnchant);
			nbt.putBoolean("enableHellfireEnchant", enableHellfireEnchant);
			nbt.putBoolean("enableDrillDroneModule", enableDrillDroneModule);
			nbt.putBoolean("enableFanDroneModule", enableFanDroneModule);
			nbt.putBoolean("enableMagnetDroneModule", enableMagnetDroneModule);
			nbt.putBoolean("enableVaultDroneModule", enableVaultDroneModule);
			nbt.putBoolean("MagnetModuleBlockLimitation", MagnetModuleBlockLimitation);
			nbt.putBoolean("enableChunkEaterEnchant", enableChunkEaterEnchant);
			return nbt;
		}

		public void syncData(LevelAccessor world) {
			this.setDirty();
			if (world instanceof Level && !world.isClientSide())
				CreateSaMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new SavedDataSyncMessage(0, this));
		}

		static MapVariables clientSide = new MapVariables();

		public static MapVariables get(LevelAccessor world) {
			if (world instanceof ServerLevelAccessor serverLevelAcc) {
				return serverLevelAcc.getLevel().getServer().getLevel(Level.OVERWORLD).getDataStorage().computeIfAbsent(MapVariables::load, MapVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class SavedDataSyncMessage {
		private final int type;
		private SavedData data;

		public SavedDataSyncMessage(FriendlyByteBuf buffer) {
			this.type = buffer.readInt();
			CompoundTag nbt = buffer.readNbt();
			if (nbt != null) {
				this.data = this.type == 0 ? new MapVariables() : new WorldVariables();
				if (this.data instanceof MapVariables mapVariables)
					mapVariables.read(nbt);
				else if (this.data instanceof WorldVariables worldVariables)
					worldVariables.read(nbt);
			}
		}

		public SavedDataSyncMessage(int type, SavedData data) {
			this.type = type;
			this.data = data;
		}

		public static void buffer(SavedDataSyncMessage message, FriendlyByteBuf buffer) {
			buffer.writeInt(message.type);
			if (message.data != null)
				buffer.writeNbt(message.data.save(new CompoundTag()));
		}

		public static void handler(SavedDataSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer() && message.data != null) {
					if (message.type == 0)
						MapVariables.clientSide = (MapVariables) message.data;
					else
						WorldVariables.clientSide = (WorldVariables) message.data;
				}
			});
			context.setPacketHandled(true);
		}
	}
}
