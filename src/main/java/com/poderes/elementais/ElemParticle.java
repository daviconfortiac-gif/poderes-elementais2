package com.poderes.elementais;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Particula generica configuravel (cor inicial/final, tamanho, gravidade, giro...). */
public class ElemParticle extends TextureSheetParticle {
    public record Style(int lifeMin, int lifeVar, float gravity, float friction, float size, float grow,
                        float[] c0, float[] c1, float spin, boolean randomRoll) {}

    private final SpriteSet sprites;
    private final Style s;

    protected ElemParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz,
                           SpriteSet sprites, Style s) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.s = s;
        this.xd = vx; this.yd = vy; this.zd = vz;
        this.lifetime = s.lifeMin() + this.random.nextInt(s.lifeVar() + 1);
        this.gravity = s.gravity();
        this.friction = s.friction();
        this.quadSize = s.size() * (0.8f + this.random.nextFloat() * 0.5f);
        this.hasPhysics = false;
        if (s.randomRoll()) { this.roll = this.random.nextFloat() * 6.2831f; this.oRoll = this.roll; }
        this.rCol = s.c0()[0]; this.gCol = s.c0()[1]; this.bCol = s.c0()[2];
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) return;
        float t = (float) this.age / (float) this.lifetime;
        setSpriteFromAge(sprites);
        this.rCol = s.c0()[0] + (s.c1()[0] - s.c0()[0]) * t;
        this.gCol = s.c0()[1] + (s.c1()[1] - s.c0()[1]) * t;
        this.bCol = s.c0()[2] + (s.c1()[2] - s.c0()[2]) * t;
        this.alpha = t < 0.15f ? t / 0.15f : 1.0f - (t - 0.15f) / 0.85f;
        this.quadSize *= 1.0f + (s.grow() - 1.0f) / Math.max(1, this.lifetime);
        this.oRoll = this.roll;
        this.roll += s.spin();
    }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    @Override
    protected int getLightColor(float partialTick) { return 15728880; } // brilha no escuro

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final Style style;
        public Provider(SpriteSet sprites, Style style) { this.sprites = sprites; this.style = style; }

        @Override
        public net.minecraft.client.particle.Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double vx, double vy, double vz) {
            return new ElemParticle(level, x, y, z, vx, vy, vz, sprites, style);
        }
    }
}
