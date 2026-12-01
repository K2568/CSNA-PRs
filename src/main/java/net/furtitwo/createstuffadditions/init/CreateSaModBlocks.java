package net.furtitwo.createstuffadditions.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import net.furtitwo.createstuffadditions.block.BrassCubeBlock;
import net.furtitwo.createstuffadditions.util.RegistryEntry;

public class CreateSaModBlocks {
	public static final RegistryEntry<Block> BRASS_CUBE = RegistryEntry.register(BuiltInRegistries.BLOCK, "brass_cube", BrassCubeBlock::new);

	/** Forces class loading (and so registration) from {@code CreateSaMod.onInitialize()}. */
	public static void init() {
	}
}
