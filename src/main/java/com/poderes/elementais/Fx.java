package com.poderes.elementais;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class Fx {
    /** particula com velocidade */
    public static void s(ServerLevel l, ParticleOptions t, Vec3 c, Vec3 v) {
        l.sendParticles(t, c.x, c.y, c.z, 0, v.x, v.y, v.z, 1.0);
    }
    public static void s(ServerLevel l, ParticleOptions t, double x, double y, double z, double vx, double vy, double vz) {
        l.sendParticles(t, x, y, z, 0, vx, vy, vz, 1.0);
    }
    public static void still(ServerLevel l, ParticleOptions t, Vec3 c) { s(l, t, c, Vec3.ZERO); }

    /** explosao esferica */
    public static void spread(ServerLevel l, ParticleOptions t, Vec3 c, int n, double r, double speed) {
        for (int i = 0; i < n; i++) {
            Vec3 o = new Vec3(Util.rnd(1), Util.rnd(1), Util.rnd(1));
            if (o.lengthSqr() < 1e-4) o = new Vec3(0, 1, 0);
            o = o.normalize();
            s(l, t, c.add(o.scale(r * Util.rnd01())), o.scale(speed * (0.5 + Util.rnd01())));
        }
    }

    public static void ring(ServerLevel l, ParticleOptions t, Vec3 c, double r, int n, double vy) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            s(l, t, c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r, Math.cos(a) * 0.04, vy, Math.sin(a) * 0.04);
        }
    }

    public static void line(ServerLevel l, ParticleOptions t, Vec3 a, Vec3 b) {
        for (double k = 0; k <= 1; k += 0.07) s(l, t, a.add(b.subtract(a).scale(k)), Vec3.ZERO);
    }
}
