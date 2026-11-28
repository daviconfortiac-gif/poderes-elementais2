package com.poderes.elementais;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class Util {
    public static double rnd(double x) { return (ThreadLocalRandom.current().nextDouble() * 2 - 1) * x; }
    public static double rnd01() { return ThreadLocalRandom.current().nextDouble(); }

    public static Vec3 flat(Vec3 v) {
        Vec3 f = new Vec3(v.x, 0, v.z);
        double l = f.length();
        return l < 1e-4 ? new Vec3(0, 0, 1) : f.scale(1 / l);
    }

    public static Vec3 aim(ServerPlayer p, double dist) {
        Vec3 f = flat(p.getLookAngle());
        return new Vec3(p.getX() + f.x * dist, p.getY(), p.getZ() + f.z * dist);
    }

    public static Vec3 target(ServerPlayer p, double max) {
        HitResult r = p.pick(max, 1.0f, false);
        return r.getLocation();
    }

    public static List<LivingEntity> near(ServerLevel l, Vec3 c, double r, Entity self) {
        AABB box = new AABB(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        return l.getEntitiesOfClass(LivingEntity.class, box, e ->
                e != self && e.isAlive() && !(e instanceof ArmorStand)
                        && e.position().add(0, e.getBbHeight() / 2, 0).distanceToSqr(c) <= r * r);
    }

    public static void hurt(ServerPlayer p, LivingEntity e, double amount) {
        e.hurt(((ServerLevel) p.level()).damageSources().playerAttack(p), (float) amount);
    }

    public static void push(Entity e, Vec3 dir, double h, double v) {
        Vec3 d = flat(dir);
        e.push(d.x * h, v, d.z * h);
        e.hurtMarked = true;
    }

    public static Vec3 dirFrom(Vec3 a, Vec3 b) { return flat(b.subtract(a)); }

    public static void effect(LivingEntity e, Holder<MobEffect> eff, int ticks, int amp) {
        e.addEffect(new MobEffectInstance(eff, ticks, amp));
    }

    public static void sound(ServerLevel l, Vec3 p, SoundEvent s, float vol, float pitch) {
        l.playSound(null, p.x, p.y, p.z, s, SoundSource.PLAYERS, vol, pitch);
    }

    public static boolean solid(ServerLevel l, Vec3 p) {
        BlockPos bp = BlockPos.containing(p);
        return !l.getBlockState(bp).getCollisionShape(l, bp).isEmpty();
    }

    public interface TickFn { void run(Vec3 pos); }
    public interface HitFn { void run(Vec3 pos, LivingEntity e); }

    /** Projetil: sai dos olhos do jogador. */
    public static void launch(ServerPlayer p, double speed, double range, double hitR, double grav,
                              boolean pierce, TickFn onTick, HitFn onHit) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 dir = p.getLookAngle().normalize();
        Vec3[] pos = {p.getEyePosition().add(dir.scale(1.0))};
        Vec3[] vel = {dir.scale(speed)};
        double[] travelled = {0};
        Set<UUID> hit = new HashSet<>();
        Sched.every(() -> {
            int n = (int) Math.ceil(speed / 0.8);
            Vec3 step = vel[0].scale(1.0 / n);
            for (int i = 0; i < n; i++) {
                pos[0] = pos[0].add(step);
                travelled[0] += step.length();
                if (solid(l, pos[0])) { onHit.run(pos[0], null); return true; }
                for (LivingEntity e : near(l, pos[0], hitR, p)) {
                    if (pierce) {
                        if (hit.add(e.getUUID())) onHit.run(pos[0], e);
                    } else { onHit.run(pos[0], e); return true; }
                }
                if (travelled[0] >= range) { if (!pierce) onHit.run(pos[0], null); return true; }
            }
            onTick.run(pos[0]);
            vel[0] = vel[0].add(0, -grav, 0);
            return false;
        });
    }
}
