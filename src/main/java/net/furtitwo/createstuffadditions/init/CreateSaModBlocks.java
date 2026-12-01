
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.furtitwo.createstuffadditions.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.Block;

import net.furtitwo.createstuffadditions.block.BrassCubeBlock;
import net.furtitwo.createstuffadditions.CreateSaMod;

public class CreateSaModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, CreateSaMod.MODID);
	public static final RegistryObject<Block> BRASS_CUBE = REGISTRY.register("brass_cube", BrassCubeBlock::new);
	// Start of user code block custom blocks
	// End of user code block custom blocks
}
