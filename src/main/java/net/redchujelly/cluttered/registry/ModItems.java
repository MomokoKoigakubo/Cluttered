package net.redchujelly.cluttered.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.item.HandDrillItem;

import java.util.LinkedHashMap;
import java.util.Map;

public class ModItems {

    public static Item HAND_DRILL;

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, name));
    }

    public static void init() {
        HAND_DRILL = Registry.register(BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "hand_drill"),
                new HandDrillItem(new Item.Properties().setId(itemKey("hand_drill")).stacksTo(1)));

        Map<String, StandingSignBlock> standingSigns = new LinkedHashMap<>();
        Map<String, WallSignBlock> wallSigns = new LinkedHashMap<>();
        Map<String, CeilingHangingSignBlock> hangingSigns = new LinkedHashMap<>();
        Map<String, WallHangingSignBlock> wallHangingSigns = new LinkedHashMap<>();

        for (var entry : ModBlocks.BLOCKS.entrySet()) {
            Identifier id = entry.getKey();
            Block block = entry.getValue();
            String name = id.getPath();

            if (block instanceof StandingSignBlock ssb) {
                standingSigns.put(name.replace("_sign", ""), ssb);
                continue;
            }
            if (block instanceof WallSignBlock wsb) {
                wallSigns.put(name.replace("_wall_sign", ""), wsb);
                continue;
            }
            if (block instanceof CeilingHangingSignBlock chsb) {
                hangingSigns.put(name.replace("_hanging_sign", ""), chsb);
                continue;
            }
            if (block instanceof WallHangingSignBlock whsb) {
                wallHangingSigns.put(name.replace("_wall_hanging_sign", ""), whsb);
                continue;
            }

            Registry.register(
                    BuiltInRegistries.ITEM, id,
                    new BlockItem(block, new Item.Properties().setId(itemKey(name)).useBlockDescriptionPrefix())
            );
        }

        for (var entry : standingSigns.entrySet()) {
            String wood = entry.getKey();
            StandingSignBlock standing = entry.getValue();
            WallSignBlock wall = wallSigns.get(wood);
            if (wall != null) {
                Registry.register(BuiltInRegistries.ITEM,
                        Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, wood + "_sign"),
                        new SignItem(standing, wall, new Item.Properties().setId(itemKey(wood + "_sign")).stacksTo(16).useBlockDescriptionPrefix()));
            }
        }

        for (var entry : hangingSigns.entrySet()) {
            String wood = entry.getKey();
            CeilingHangingSignBlock hanging = entry.getValue();
            WallHangingSignBlock wallHanging = wallHangingSigns.get(wood);
            if (wallHanging != null) {
                Registry.register(BuiltInRegistries.ITEM,
                        Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, wood + "_hanging_sign"),
                        new HangingSignItem(hanging, wallHanging, new Item.Properties().setId(itemKey(wood + "_hanging_sign")).stacksTo(16).useBlockDescriptionPrefix()));
            }
        }
    }
}