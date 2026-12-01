package net.furtitwo.createstuffadditions.network;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;

import net.furtitwo.createstuffadditions.CreateSaMod;

import java.util.Collection;

public class CreateSaModVariables {
	public static double db_y = 0;
	public static double db_z = 0;
	public static double db_x = 0;

	/**
	 * Common side (onInitialize): sends the saved data to players joining or changing dimension.
	 * The S2C receiver is registered on the client by {@code client.CreateSaClientNetwork.init()}.
	 */
	public static void init() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			SavedData mapdata = MapVariables.get(player.level());
			SavedData worlddata = WorldVariables.get(player.level());
			if (mapdata != null)
				new SavedDataSyncMessage(0, mapdata).sendTo(player);
			if (worlddata != null)
				new SavedDataSyncMessage(1, worlddata).sendTo(player);
		});
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
			SavedData worlddata = WorldVariables.get(destination);
			if (worlddata != null)
				new SavedDataSyncMessage(1, worlddata).sendTo(player);
		});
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
				new SavedDataSyncMessage(1, this).sendTo(PlayerLookup.world(level));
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
			if (world instanceof ServerLevel level)
				new SavedDataSyncMessage(0, this).sendTo(PlayerLookup.all(level.getServer()));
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

	/** Server to client: replaces the client copy of the map (type 0) or world (type 1) variables. */
	public static class SavedDataSyncMessage {
		public static final ResourceLocation ID = new ResourceLocation(CreateSaMod.MODID, "saved_data_sync");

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
			// writeNbt(null) writes the "no tag" marker, read back as null (the Forge version wrote nothing, which broke decoding)
			buffer.writeNbt(message.data != null ? message.data.save(new CompoundTag()) : null);
		}

		public void sendTo(ServerPlayer player) {
			FriendlyByteBuf buf = PacketByteBufs.create();
			buffer(this, buf);
			ServerPlayNetworking.send(player, ID, buf);
		}

		public void sendTo(Collection<ServerPlayer> players) {
			for (ServerPlayer player : players)
				sendTo(player);
		}

		/** Client side: called on the client thread by the receiver registered in {@code client.CreateSaClientNetwork}. */
		public void applyOnClient() {
			if (data == null)
				return;
			if (type == 0)
				MapVariables.clientSide = (MapVariables) data;
			else
				WorldVariables.clientSide = (WorldVariables) data;
		}
	}
}
