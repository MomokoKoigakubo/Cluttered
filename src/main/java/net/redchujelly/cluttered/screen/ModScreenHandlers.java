package net.redchujelly.cluttered.screen;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.redchujelly.cluttered.ClutteredMod;

public class ModScreenHandlers {

    public static MenuType<StorageScreenHandler> STORAGE_1_ROW;
    public static MenuType<StorageScreenHandler> STORAGE_2_ROW;
    public static MenuType<StorageScreenHandler> STORAGE_3_ROW;
    public static MenuType<StorageScreenHandler> STORAGE_4_ROW;
    public static MenuType<StorageScreenHandler> STORAGE_6_ROW;

    public static void init() {
        STORAGE_1_ROW = register("storage_1", 1);
        STORAGE_2_ROW = register("storage_2", 2);
        STORAGE_3_ROW = register("storage_3", 3);
        STORAGE_4_ROW = register("storage_4", 4);
        STORAGE_6_ROW = register("storage_6", 6);
    }

    private static MenuType<StorageScreenHandler> register(String name, int rows) {
        return Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, name),
            new MenuType<>((syncId, inv) -> new StorageScreenHandler(
                getMenuType(rows), syncId, inv,
                new net.minecraft.world.SimpleContainer(rows * 9), rows
            ), FeatureFlags.DEFAULT_FLAGS)
        );
    }

    public static MenuType<StorageScreenHandler> getMenuType(int rows) {
        return switch (rows) {
            case 1 -> STORAGE_1_ROW;
            case 2 -> STORAGE_2_ROW;
            case 4 -> STORAGE_4_ROW;
            case 6 -> STORAGE_6_ROW;
            default -> STORAGE_3_ROW;
        };
    }
}