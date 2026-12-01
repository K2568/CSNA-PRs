package net.furtitwo.createstuffadditions.mixins.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.client.equipment.SteamBarDecorator;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * PORT: Forge's {@code IItemDecorator} / {@code RegisterItemDecorationsEvent} have no Fabric API equivalent. Forge runs the
 * decorators at the end of {@code renderItemDecorations} (after count, durability bar and cooldown): same place here.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsItemDecorationsMixin {
	@Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
	private void create_sa$renderSteamBars(Font font, ItemStack stack, int x, int y, @Nullable String text, CallbackInfo ci) {
		if (SteamBarDecorator.appliesTo(stack))
			SteamBarDecorator.INSTANCE.render((GuiGraphics) (Object) this, font, stack, x, y);
	}
}
