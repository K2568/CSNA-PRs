package net.furtitwo.createstuffadditions.events;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.client.equipment.ArmorModelCache;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisual;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisuals;
import net.furtitwo.createstuffadditions.client.equipment.FuelableChestplateLayer;
import net.furtitwo.createstuffadditions.client.equipment.SteamBarDecorator;
import net.furtitwo.createstuffadditions.fuel.FuelableItem;

import net.minecraftforge.client.event.RegisterItemDecorationsEvent;

import net.minecraft.core.registries.BuiltInRegistries;

import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(Dist.CLIENT)
public class ClientEvents {
	/** Chestplate worn by the local player when it replaces the first-person arm, refreshed every client tick. */
	@Nullable
	private static Item firstPersonItem;

	@SubscribeEvent
	public static void onTickPost(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		firstPersonItem = null;
		if (mc.level == null || mc.player == null)
			return;
		Item chest = mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem();
		ChestplateVisual visual = ChestplateVisuals.get(chest);
		if (visual != null && visual.firstPerson() != null)
			firstPersonItem = chest;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onRenderArm(RenderArmEvent event) {
		Item item = firstPersonItem;
		if (item == null)
			return;
		ChestplateVisual.FirstPerson spec = ChestplateVisuals.get(item).firstPerson();
		ChestplateVisual.Parts parts = ArmorModelCache.firstPerson(item, spec);
		ModelPart arm = event.getArm() == HumanoidArm.LEFT ? parts.leftArm() : parts.rightArm();
		arm.xRot = 0;
		arm.render(event.getPoseStack(), event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(spec.texture())), event.getPackedLight(), OverlayTexture.NO_OVERLAY);
		event.setCanceled(true);
	}

	@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class ModBusEvents {
		@SubscribeEvent
		public static void addEntityRendererLayers(EntityRenderersEvent.AddLayers event) {
			ArmorModelCache.clear();
			FuelableChestplateLayer.registerOnAll(event);
		}

		@SubscribeEvent
		public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
			for (Item item : BuiltInRegistries.ITEM)
				if (item instanceof FuelableItem fuelable && fuelable.getFuelType().tankCount() > 1)
					event.register(item, SteamBarDecorator.INSTANCE);
		}
	}
}
