package net.redchujelly.cluttered.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.world.level.block.Block;
import net.redchujelly.cluttered.registry.ModBlockEntities;
import net.redchujelly.cluttered.registry.ModBlocks;
import net.redchujelly.cluttered.registry.ModEntities;
import net.redchujelly.cluttered.screen.ModScreenHandlers;

public class ClutteredClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.CHAIR_ENTITY, ChairEntityRenderer::new);

        MenuScreens.register(ModScreenHandlers.STORAGE_1_ROW, StorageScreen::new);
        MenuScreens.register(ModScreenHandlers.STORAGE_2_ROW, StorageScreen::new);
        MenuScreens.register(ModScreenHandlers.STORAGE_3_ROW, StorageScreen::new);
        MenuScreens.register(ModScreenHandlers.STORAGE_4_ROW, StorageScreen::new);
        MenuScreens.register(ModScreenHandlers.STORAGE_6_ROW, StorageScreen::new);

        BlockEntityRenderers.register(ModBlockEntities.SIGN_BE, SignRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.HANGING_SIGN_BE, HangingSignRenderer::new);

        for (Block block : ModBlocks.BLOCKS.values()) {
            BlockRenderLayerMap.putBlock(block, ChunkSectionLayer.CUTOUT);
        }
    }
}
