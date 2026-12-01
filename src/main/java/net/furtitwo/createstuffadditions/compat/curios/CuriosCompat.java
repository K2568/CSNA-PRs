package net.furtitwo.createstuffadditions.compat.curios;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

import net.furtitwo.createstuffadditions.init.CreateSaModItems;
import net.furtitwo.createstuffadditions.item.CuriosJetpackItem;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.function.Predicate;

/** Curios API calls. Only loaded when Curios is present (see {@link Curios}). */
final class CuriosCompat {
	private static final TagKey<Item> JETPACKS = ItemTags.create(new ResourceLocation("create_sa:jetpack"));

	private CuriosCompat() {
	}

	static void init(IEventBus modBus) {
		modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(CuriosCompat::registerCurios));
		if (FMLEnvironment.dist.isClient())
			modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(CuriosClientCompat::registerRenderers));
	}

	private static void registerCurios() {
		CuriosApi.registerCurio(CreateSaModItems.CURIOS_JETPACK.get(), new ICurioItem() {
			@Override
			public void curioTick(SlotContext slotContext, ItemStack stack) {
				if (!(slotContext.entity() instanceof Player player) || !(stack.getItem() instanceof CuriosJetpackItem jetpack))
					return;
				if (player.getItemBySlot(EquipmentSlot.CHEST).is(JETPACKS)) {
					dropSecondJetpack(slotContext, player, stack);
					return;
				}
				jetpack.tickInCurioSlot(stack, player);
			}
		});
	}

	/** A jetpack chestplate is already worn: the back jetpack leaves its slot and is tossed like with the drop key. Server side. */
	private static void dropSecondJetpack(SlotContext slotContext, Player player, ItemStack stack) {
		if (player.level().isClientSide())
			return;
		ItemStack dropped = stack.copy();
		CuriosApi.getCuriosInventory(player).ifPresent(inventory -> inventory.setEquippedCurio(slotContext.identifier(), slotContext.index(), ItemStack.EMPTY));
		player.drop(dropped, false, true);
		player.displayClientMessage(Component.translatable("message.create_sa.only_one_jetpack"), true);
	}

	static ItemStack findFirst(LivingEntity entity, Predicate<ItemStack> filter) {
		return CuriosApi.getCuriosInventory(entity).resolve().flatMap(inventory -> inventory.findFirstCurio(filter)).map(result -> result.stack()).orElse(ItemStack.EMPTY);
	}
}
