package com.poderes.elementais;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModParticles {
    public static final SimpleParticleType FIRE_FLAME = FabricParticleTypes.simple(true);
    public static final SimpleParticleType FIRE_EMBER = FabricParticleTypes.simple(true);
    public static final SimpleParticleType FIRE_SMOKE = FabricParticleTypes.simple(true);
    public static final SimpleParticleType WATER_DROP = FabricParticleTypes.simple(true);
    public static final SimpleParticleType WATER_MIST = FabricParticleTypes.simple(true);
    public static final SimpleParticleType EARTH_ROCK = FabricParticleTypes.simple(true);
    public static final SimpleParticleType EARTH_DUST = FabricParticleTypes.simple(true);
    public static final SimpleParticleType AIR_SWIRL = FabricParticleTypes.simple(true);
    public static final SimpleParticleType AIR_STREAK = FabricParticleTypes.simple(true);
    public static final SimpleParticleType LIGHTNING_SPARK = FabricParticleTypes.simple(true);
    public static final SimpleParticleType LIGHTNING_GLOW = FabricParticleTypes.simple(true);

    private static void reg(String name, SimpleParticleType t) {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.fromNamespaceAndPath(ElementosMod.MOD_ID, name), t);
    }

    public static void register() {
        reg("fire_flame", FIRE_FLAME); reg("fire_ember", FIRE_EMBER); reg("fire_smoke", FIRE_SMOKE);
        reg("water_drop", WATER_DROP); reg("water_mist", WATER_MIST);
        reg("earth_rock", EARTH_ROCK); reg("earth_dust", EARTH_DUST);
        reg("air_swirl", AIR_SWIRL); reg("air_streak", AIR_STREAK);
        reg("lightning_spark", LIGHTNING_SPARK); reg("lightning_glow", LIGHTNING_GLOW);
    }
}
