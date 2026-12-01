package net.furtitwo.createstuffadditions.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

import net.furtitwo.createstuffadditions.util.TooltipLines;
import net.furtitwo.createstuffadditions.logic.tank.TankFilling;

import java.util.List;

public class CreativeFillingTankItem extends Item {
	public CreativeFillingTankItem() {
		super(new Item.Properties().stacksTo(1).rarity(Rarity.COMMON));
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return (int) 12;
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 14837202;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, @Nullable Level tooltipLevel, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, tooltipLevel, list, flag);
		// PORT: @OnlyIn(Dist.CLIENT) removed; Screen (client class) is only touched on a client environment.
		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && Screen.hasShiftDown()) {
			list.add(Component.literal(Component.translatable("item_desc.holdshift").getString().replace("\u00A77", "\u00A7f") + ""));
			list.add(Component.literal(" "));
			list.addAll(TooltipLines.wrap(Component.translatable("item_desc.creative_tank.desc").getString(), 0));
		} else {
			list.add(Component.literal(Component.translatable("item_desc.holdshift").getString() + ""));
		}
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		TankFilling.onCreativeTankTick(world, entity);
	}
}
