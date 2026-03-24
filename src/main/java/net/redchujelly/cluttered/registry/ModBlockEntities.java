package net.redchujelly.cluttered.registry;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.block.ClutteredHangingSignBlockEntity;
import net.redchujelly.cluttered.block.ClutteredSignBlockEntity;
import net.redchujelly.cluttered.block.CustomJukeboxBlockEntity;
import net.redchujelly.cluttered.block.StorageBlockEntity;

public class ModBlockEntities {

    public static BlockEntityType<StorageBlockEntity> STORAGE_BE;
    public static BlockEntityType<CustomJukeboxBlockEntity> JUKEBOX_BE;
    public static BlockEntityType<ClutteredSignBlockEntity> SIGN_BE;
    public static BlockEntityType<ClutteredHangingSignBlockEntity> HANGING_SIGN_BE;

    public static void init() {
        STORAGE_BE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "storage_block_entity"),
                FabricBlockEntityTypeBuilder.create(StorageBlockEntity::new, ModBlocks.getStorageBlocks())
                        .build()
        );
        JUKEBOX_BE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "jukebox_block_entity"),
                FabricBlockEntityTypeBuilder.create(CustomJukeboxBlockEntity::new, ModBlocks.getJukeboxBlocks())
                        .build()
        );
        SIGN_BE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "sign_block_entity"),
                FabricBlockEntityTypeBuilder.create(ClutteredSignBlockEntity::new, ModBlocks.getSignBlocks())
                        .build()
        );
        HANGING_SIGN_BE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "hanging_sign_block_entity"),
                FabricBlockEntityTypeBuilder.create(ClutteredHangingSignBlockEntity::new, ModBlocks.getHangingSignBlocks())
                        .build()
        );
    }
}