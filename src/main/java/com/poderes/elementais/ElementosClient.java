package com.poderes.elementais;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import com.poderes.elementais.ElemParticle.Style;

public class ElementosClient implements ClientModInitializer {
    private static float[] rgb(int hex) {
        return new float[]{((hex >> 16) & 255) / 255f, ((hex >> 8) & 255) / 255f, (hex & 255) / 255f};
    }

    private static void reg(net.minecraft.core.particles.SimpleParticleType t, Style s) {
        ParticleFactoryRegistry.getInstance().register(t, sprites -> new ElemParticle.Provider(sprites, s));
    }

    @Override
    public void onInitializeClient() {
        // Fogo: chama animada (8 quadros), brasas e fumaca
        reg(ModParticles.FIRE_FLAME,  new Style(10, 8, -0.04f, 0.90f, 0.32f, 0.4f, rgb(0xFFF0B0), rgb(0xC01800), 0f, false));
        reg(ModParticles.FIRE_EMBER,  new Style(14, 14, -0.03f, 0.92f, 0.09f, 0.4f, rgb(0xFFE890), rgb(0xFF2A00), 0f, true));
        reg(ModParticles.FIRE_SMOKE,  new Style(24, 12, -0.02f, 0.95f, 0.45f, 2.2f, rgb(0x505050), rgb(0x202020), 0f, true));
        // Agua
        reg(ModParticles.WATER_DROP,  new Style(10, 8, 0.35f, 0.96f, 0.14f, 1.0f, rgb(0xA8DCFF), rgb(0x3A86E6), 0f, false));
        reg(ModParticles.WATER_MIST,  new Style(16, 10, -0.005f, 0.95f, 0.55f, 1.8f, rgb(0xCFEFFF), rgb(0xBFE6FF), 0f, true));
        // Terra
        reg(ModParticles.EARTH_ROCK,  new Style(14, 10, 0.6f, 0.96f, 0.14f, 1.0f, rgb(0xA08060), rgb(0x6E5237), 0.18f, true));
        reg(ModParticles.EARTH_DUST,  new Style(18, 10, -0.005f, 0.94f, 0.6f, 1.9f, rgb(0xC0A27A), rgb(0xA08A66), 0f, true));
        // Ar
        reg(ModParticles.AIR_SWIRL,   new Style(12, 8, 0f, 0.98f, 0.55f, 1.0f, rgb(0xFFFFFF), rgb(0xBEE6FF), 0.05f, true));
        reg(ModParticles.AIR_STREAK,  new Style(8, 5, 0f, 0.98f, 0.7f, 0.8f, rgb(0xFFFFFF), rgb(0xBFE6FF), 0f, true));
        // Raio
        reg(ModParticles.LIGHTNING_SPARK, new Style(6, 6, 0f, 0.90f, 0.3f, 0.7f, rgb(0xFFFFFF), rgb(0xFFC400), 0f, true));
        reg(ModParticles.LIGHTNING_GLOW,  new Style(5, 3, 0f, 1.0f, 0.55f, 0.6f, rgb(0xFFF3B0), rgb(0xFFD21E), 0f, false));
    }
}
