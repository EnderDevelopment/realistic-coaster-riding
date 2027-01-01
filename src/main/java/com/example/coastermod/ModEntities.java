package com.example.coastermod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.Level;

public final class ModEntities {
    public static final EntityType<CoasterMinecart> COASTER_CART =
            register("coaster_cart", EntityType.Builder
                    .<CoasterMinecart>of(CoasterMinecart::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .passengerAttachments(new net.minecraft.world.phys.Vec3(0.0, 0.15, 0.0),
                                          new net.minecraft.world.phys.Vec3(0.0, 0.15, 0.3),
                                          new net.minecraft.world.phys.Vec3(0.0, 0.15, -0.3),
                                          new net.minecraft.world.phys.Vec3(0.0, 0.55, 0.3),
                                          new net.minecraft.world.phys.Vec3(0.0, 0.55, -0.3))
                    .clientTrackingRange(8)
                    .updateInterval(10));

    private ModEntities() {
    }

    private static <T extends AbstractMinecart> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key =
                ResourceKey.create(Registries.ENTITY_TYPE,
                        Identifier.fromNamespaceAndPath(CoasterMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
        // triggers static initialization and registration
    }
}
