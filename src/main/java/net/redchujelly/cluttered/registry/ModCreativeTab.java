package net.redchujelly.cluttered.registry;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.block.FullBlock;
import net.redchujelly.cluttered.block.FurnitureBlock;

import java.util.Set;

public class ModCreativeTab {

    private static final Set<String> BUILDING_SUFFIXES = Set.of(
            "_log", "_wood", "_planks", "_stairs", "_slab", "_fence", "_fence_gate",
            "_door", "_trapdoor", "_button", "_pressure_plate", "_leaves", "_sapling",
            "_sign", "_hanging_sign", "_wall_sign", "_wall_hanging_sign",
            "_bookshelf", "_window", "_wainscoting"
    );

    private static final Set<String> BUILDING_CONTAINS = Set.of(
            "wallpaper", "tile", "panel", "pillar", "balustrade", "picket_fence",
            "finial", "bracket", "subway", "bricks", "chalcedony", "marble",
            "meander", "textile", "polished", "chiseled", "border", "acanthus",
            "helix", "sun_block", "carpet", "planter", "wicker", "eye_block",
            "gingerbread", "diamond_tiles", "greenhouse_window"
    );

    private static boolean isBuildingBlock(String name, Block block) {
        if (block instanceof FullBlock) return true;

        for (String suffix : BUILDING_SUFFIXES) {
            if (name.endsWith(suffix)) return true;
        }

        for (String pattern : BUILDING_CONTAINS) {
            if (name.contains(pattern)) return true;
        }

        if (block instanceof RotatedPillarBlock) return true;
        if (block instanceof StairBlock) return true;
        if (block instanceof SlabBlock) return true;
        if (block instanceof FenceBlock) return true;
        if (block instanceof FenceGateBlock) return true;
        if (block instanceof DoorBlock) return true;
        if (block instanceof TrapDoorBlock) return true;
        if (block instanceof ButtonBlock) return true;
        if (block instanceof PressurePlateBlock) return true;
        if (block instanceof LeavesBlock) return true;

        return false;
    }

    private static void addSignItems(CreativeModeTab.Output output) {
        for (var entry : ModBlocks.BLOCKS.entrySet()) {
            String name = entry.getKey().getPath();
            Block block = entry.getValue();
            if (block instanceof StandingSignBlock || block instanceof CeilingHangingSignBlock) {
                Item item = block.asItem();
                if (item != net.minecraft.world.item.Items.AIR) {
                    output.accept(item);
                }
            }
        }
    }

    private static boolean isSkippedBlock(Block block) {
        return block instanceof StandingSignBlock
                || block instanceof WallSignBlock
                || block instanceof CeilingHangingSignBlock
                || block instanceof WallHangingSignBlock;
    }

    public static void init() {
        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "cluttered_block_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("creativetab.cluttered_tab"))
                        .icon(() -> {
                            Block b = ModBlocks.BLOCKS.getOrDefault(
                                    Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "willow_planks"),
                                    ModBlocks.BLOCKS.values().iterator().next());
                            return new ItemStack(b);
                        })
                        .displayItems((params, output) -> {
                            for (var entry : ModBlocks.BLOCKS.entrySet()) {
                                Block block = entry.getValue();
                                String name = entry.getKey().getPath();
                                if (isSkippedBlock(block)) continue;
                                if (isBuildingBlock(name, block)) {
                                    output.accept(block);
                                }
                            }
                            addSignItems(output);
                        })
                        .build()
        );

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "cluttered_furniture_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("creativetab.cluttered_furniture_tab"))
                        .icon(() -> {
                            Block b = ModBlocks.BLOCKS.getOrDefault(
                                    Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "endtable_decor"),
                                    ModBlocks.BLOCKS.values().iterator().next());
                            return new ItemStack(b);
                        })
                        .displayItems((params, output) -> {
                            for (var entry : ModBlocks.BLOCKS.entrySet()) {
                                Block block = entry.getValue();
                                String name = entry.getKey().getPath();
                                if (isSkippedBlock(block)) continue;
                                if (!isBuildingBlock(name, block)) {
                                    output.accept(block);
                                }
                            }
                            output.accept(ModItems.HAND_DRILL);
                        })
                        .build()
        );
    }
}