package net.furtitwo.createstuffadditions.mixins.items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;

import net.furtitwo.createstuffadditions.item.armor.PiglinNeutralArmor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** PORT: Forge patched {@code isWearingGold} to ask {@code makesPiglinsNeutral} of every worn piece; here through {@link PiglinNeutralArmor}. */
@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
	@ModifyReturnValue(method = "isWearingGold", at = @At("RETURN"))
	private static boolean create_sa$neutralArmor(boolean original, LivingEntity entity) {
		if (original)
			return true;
		for (ItemStack armor : entity.getArmorSlots())
			if (armor.getItem() instanceof PiglinNeutralArmor neutral && neutral.makesPiglinsNeutral(armor, entity))
				return true;
		return false;
	}
}
