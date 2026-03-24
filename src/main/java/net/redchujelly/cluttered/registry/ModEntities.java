package net.redchujelly.cluttered.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.redchujelly.cluttered.ClutteredMod;
import net.redchujelly.cluttered.entity.ChairEntity;

public class ModEntities {

    public static EntityType<ChairEntity> CHAIR_ENTITY;

    public static void init() {
        CHAIR_ENTITY = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "chair_entity"),
                EntityType.Builder.<ChairEntity>of(ChairEntity::new, MobCategory.MISC)
                        .sized(1.0f, 1.0f)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ClutteredMod.MOD_ID, "chair_entity")))
        );
    }
}