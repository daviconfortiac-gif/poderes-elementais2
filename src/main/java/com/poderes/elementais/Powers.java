package com.poderes.elementais;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public final class Powers {
    private static final double[] LV_D = {1, 1.5, 2.2};   // multiplicador de dano
    private static final double[] LV_A = {1, 1.3, 1.7};   // multiplicador de area/alcance
    private static final Map<String, Integer> INDEX = new HashMap<>();
    private static final Map<String, Long> CD = new HashMap<>();

    private static String key(ServerPlayer p, Element e) { return p.getUUID() + ":" + e.id; }

    public static int index(ServerPlayer p, Element e) { return INDEX.getOrDefault(key(p, e), 0); }

    public static int cycle(ServerPlayer p, Element e) {
        int n = (index(p, e) + 1) % 5;
        INDEX.put(key(p, e), n);
        return n;
    }

    public static int cooldownLeft(ServerPlayer p, Element e, int idx) {
        long until = CD.getOrDefault(key(p, e) + ":" + idx, 0L);
        long now = p.serverLevel().getGameTime();
        return (int) Math.max(0, until - now);
    }

    /** retorna true se o poder foi lancado */
    public static boolean cast(ServerPlayer p, Element el, int idx, int lv) {
        if (idx == 4) lv = 1;
        if (cooldownLeft(p, el, idx) > 0) return false;
        long ticks = Math.round(el.cooldownSeconds[idx] * 20 * (1 + 0.35 * (lv - 1)));
        CD.put(key(p, el) + ":" + idx, p.serverLevel().getGameTime() + ticks);
        double d = LV_D[lv - 1], a = LV_A[lv - 1];
        switch (el) {
            case FIRE -> fire(p, idx, lv, d, a);
            case WATER -> water(p, idx, lv, d, a);
            case EARTH -> earth(p, idx, lv, d, a);
            case AIR -> air(p, idx, lv, d, a);
            case LIGHTNING -> lightning(p, idx, lv, d, a);
        }
        p.displayClientMessage(Component.literal(el.color + "§l" + el.names[idx] + "!" + (idx < 4 && lv > 1 ? " §fNv." + lv : "")), true);
        return true;
    }

    private static double rnd(double x) { return Util.rnd(x); }

    /* ============================ FOGO ============================ */
    private static void fireBurst(ServerPlayer p, Vec3 pos, double radius, double dmg, int lv) {
        ServerLevel l = (ServerLevel) p.level();
        Util.sound(l, pos, SoundEvents.DRAGON_FIREBALL_EXPLODE, 0.8f + 0.1f * lv, 1.3f);
        Fx.still(l, ParticleTypes.EXPLOSION, pos);
        Fx.spread(l, ModParticles.FIRE_FLAME, pos.add(0, 0.5, 0), 14 + lv * 8, radius * 0.6, 0.18);
        Fx.spread(l, ModParticles.FIRE_EMBER, pos.add(0, 0.5, 0), 20, radius * 0.5, 0.25);
        Fx.spread(l, ModParticles.FIRE_SMOKE, pos.add(0, 0.8, 0), 6, radius * 0.4, 0.05);
        for (LivingEntity e : Util.near(l, pos, radius, p)) {
            Util.hurt(p, e, dmg);
            e.setRemainingFireTicks((4 + lv) * 20);
            Util.push(e, Util.dirFrom(pos, e.position()), 0.9, 0.4);
        }
    }

    private static void fire(ServerPlayer p, int idx, int lv, double d, double a) {
        ServerLevel l = (ServerLevel) p.level();
        Util.effect(p, MobEffects.FIRE_RESISTANCE, 200, 0);
        Vec3 f = Util.flat(p.getLookAngle()), o = p.position();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        switch (idx) {
            case 0 -> {
                Util.sound(l, o, SoundEvents.BLAZE_SHOOT, 1f, 1.2f - 0.2f * lv);
                Util.launch(p, 1.6, 32 * a, 1.2 + 0.2 * lv, 0, false,
                        pos -> {
                            for (int i = 0; i < lv; i++) Fx.s(l, ModParticles.FIRE_FLAME, pos.add(rnd(0.2 * lv), rnd(0.2 * lv), rnd(0.2 * lv)), Vec3.ZERO);
                            Fx.s(l, ModParticles.FIRE_EMBER, pos, new Vec3(rnd(0.05), 0.03, rnd(0.05)));
                            Fx.s(l, ModParticles.FIRE_SMOKE, pos, new Vec3(0, 0.02, 0));
                        },
                        (pos, e) -> fireBurst(p, pos, 3 * a, 7 * d, lv));
            }
            case 1 -> {
                Set<UUID> hit = new HashSet<>();
                int len = (int) Math.round(12 * a);
                Util.sound(l, o, SoundEvents.BLAZE_SHOOT, 1f, 0.7f);
                for (int i = 1; i <= len; i++) {
                    int k = i;
                    Sched.later(i, () -> {
                        Vec3 c = o.add(f.scale(k));
                        for (int w = -1; w <= 1; w++) {
                            Vec3 q = c.add(side.scale(w)).add(0, 0.3, 0);
                            Fx.s(l, ModParticles.FIRE_FLAME, q, new Vec3(0, 0.03, 0));
                            Fx.s(l, ModParticles.FIRE_EMBER, q, new Vec3(rnd(0.05), 0.05, rnd(0.05)));
                        }
                        Fx.s(l, ModParticles.FIRE_SMOKE, c.add(0, 0.8, 0), new Vec3(0, 0.03, 0));
                        for (LivingEntity e : Util.near(l, c, 2, p)) {
                            if (!hit.add(e.getUUID())) continue;
                            Util.hurt(p, e, 5 * d);
                            e.setRemainingFireTicks((5 + lv) * 20);
                        }
                    });
                }
            }
            case 2 -> {
                Set<UUID> hit = new HashSet<>();
                Util.sound(l, o, SoundEvents.GHAST_SHOOT, 1f, 0.8f);
                double[] base = {3, 5, 7};
                for (int k = 0; k < 3; k++) {
                    double r = base[k] * a;
                    Sched.later(k * 2 + 1, () -> {
                        Fx.ring(l, ModParticles.FIRE_FLAME, o.add(0, 0.3, 0), r, (int) (r * 6), 0.05);
                        Fx.ring(l, ModParticles.FIRE_EMBER, o.add(0, 0.5, 0), r, (int) (r * 3), 0.1);
                        for (LivingEntity e : Util.near(l, o, r + 1.5, p)) {
                            if (!hit.add(e.getUUID())) continue;
                            Util.hurt(p, e, 6 * d);
                            e.setRemainingFireTicks(100);
                            Util.push(e, Util.dirFrom(o, e.position()), 1.3, 0.5);
                        }
                    });
                }
            }
            case 3 -> {
                Set<UUID> hit = new HashSet<>();
                Util.sound(l, o, SoundEvents.BLAZE_SHOOT, 1f, 0.6f);
                p.setDeltaMovement(f.x * (1.4 + 0.3 * lv), 0.2, f.z * (1.4 + 0.3 * lv));
                p.hurtMarked = true;
                Sched.loop(10 + 3 * lv, t -> {
                    Vec3 c = p.position();
                    Fx.spread(l, ModParticles.FIRE_FLAME, c.add(0, 0.6, 0), 4, 0.4, 0.05);
                    Fx.s(l, ModParticles.FIRE_EMBER, c.add(0, 0.4, 0), new Vec3(rnd(0.1), 0.1, rnd(0.1)));
                    Fx.s(l, ModParticles.FIRE_SMOKE, c.add(0, 0.9, 0), new Vec3(0, 0.03, 0));
                    for (LivingEntity e : Util.near(l, c, 2.2, p)) {
                        if (!hit.add(e.getUUID())) continue;
                        Util.hurt(p, e, 6 * d);
                        e.setRemainingFireTicks(120);
                        Util.push(e, f, 1.0, 0.4);
                    }
                });
            }
            default -> {
                Set<UUID> hit = new HashSet<>();
                Util.sound(l, o, SoundEvents.LIGHTNING_BOLT_THUNDER, 1f, 0.7f);
                Sched.loop(12, t -> {
                    double r = 2 + t;
                    Fx.ring(l, ModParticles.FIRE_FLAME, o.add(0, 0.3, 0), r, (int) (r * 5), 0.06);
                    Fx.ring(l, ModParticles.FIRE_EMBER, o.add(0, 0.8, 0), r, (int) (r * 2), 0.15);
                    if (t % 3 == 0) Fx.ring(l, ModParticles.FIRE_SMOKE, o.add(0, 1.0, 0), r, (int) (r * 2), 0.05);
                    for (LivingEntity e : Util.near(l, o, r + 1.5, p)) {
                        if (!hit.add(e.getUUID())) continue;
                        Util.hurt(p, e, 12);
                        e.setRemainingFireTicks(160);
                        Util.push(e, Util.dirFrom(o, e.position()), 1.6, 0.6);
                    }
                });
            }
        }
    }

    /* ============================ AGUA ============================ */
    private static void water(ServerPlayer p, int idx, int lv, double d, double a) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 f = Util.flat(p.getLookAngle()), o = p.position();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        switch (idx) {
            case 0 -> {
                Util.sound(l, o, SoundEvents.GENERIC_SPLASH, 1f, 1.2f);
                Set<UUID> hit = new HashSet<>();
                int len = (int) Math.round(14 * a);
                Vec3 eye = p.getEyePosition(), look = p.getLookAngle().normalize();
                for (int i = 1; i <= len; i++) {
                    int k = i;
                    Sched.later(k / 2, () -> {
                        Vec3 c = eye.add(look.scale(k));
                        for (int n = 0; n < 3; n++) Fx.s(l, ModParticles.WATER_DROP, c.add(rnd(0.2), rnd(0.2), rnd(0.2)), look.scale(0.1));
                        Fx.s(l, ModParticles.WATER_MIST, c, Vec3.ZERO);
                        for (LivingEntity e : Util.near(l, c, 1.5, p)) {
                            if (!hit.add(e.getUUID())) continue;
                            Util.hurt(p, e, 4 * d);
                            Util.push(e, f, 1.5, 0.3);
                        }
                    });
                }
            }
            case 1 -> {
                Util.sound(l, o, SoundEvents.GENERIC_SPLASH, 1.3f, 0.6f);
                Set<UUID> hit = new HashSet<>();
                int W = (int) Math.round(3 * a);
                Sched.loop(16, t -> {
                    Vec3 c = o.add(f.scale(t + 1.5));
                    for (int w = -W; w <= W; w++) {
                        Vec3 q = c.add(side.scale(w * 0.8));
                        for (int h = 0; h < 4; h++) Fx.s(l, ModParticles.WATER_DROP, q.add(rnd(0.3), h * 0.8, rnd(0.3)), f.scale(0.15).add(0, 0.05, 0));
                        Fx.s(l, ModParticles.WATER_MIST, q.add(0, 1.0, 0), f.scale(0.08));
                    }
                    for (LivingEntity e : Util.near(l, c, 2.6 * a, p)) {
                        if (!hit.add(e.getUUID())) continue;
                        Util.hurt(p, e, 5 * d);
                        Util.push(e, f, 1.4, 0.5);
                    }
                });
            }
            case 2 -> {
                double R = 6 * a;
                Util.sound(l, o, SoundEvents.AMBIENT_UNDERWATER_ENTER, 1f, 1.4f);
                Sched.loop(60, t -> {
                    Vec3 c = p.position();
                    for (int i = 0; i < 4; i++) Fx.s(l, ModParticles.WATER_DROP, c.add(rnd(R), 4, rnd(R)), new Vec3(0, -0.1, 0));
                    if (t % 3 == 0) Fx.s(l, ParticleTypes.HEART, c.add(rnd(R * 0.7), 0.5 + (t % 15) * 0.1, rnd(R * 0.7)), Vec3.ZERO);
                    if (t % 6 == 0) Fx.ring(l, ModParticles.WATER_MIST, c.add(0, 0.2, 0), 1 + t / 5.0, 20, 0.02);
                    if (t % 20 == 0) {
                        p.heal((float) (3 * d));
                        Util.effect(p, MobEffects.REGENERATION, 120, 1);
                        for (LivingEntity e : Util.near(l, c, R, p)) {
                            if (e instanceof Player) { e.heal((float) (3 * d)); Util.effect(e, MobEffects.REGENERATION, 120, 1); }
                        }
                    }
                });
            }
            case 3 -> {
                Vec3 c = Util.aim(p, 7);
                double R = 4 * a;
                Util.sound(l, c, SoundEvents.AMBIENT_UNDERWATER_ENTER, 1f, 0.6f);
                Sched.loop(80 + 20 * lv, t -> {
                    for (int h = 0; h < 8; h++) {
                        double ang = t * 0.5 + h * 0.8, r = 0.6 + h * 0.4 * a;
                        double cx = Math.cos(ang), sz = Math.sin(ang);
                        Fx.s(l, ModParticles.WATER_DROP, c.x + cx * r, c.y + h * 0.35, c.z + sz * r, -sz * 0.25, 0.08, cx * 0.25);
                        if (h % 2 == 0) Fx.s(l, ModParticles.WATER_MIST, c.x + cx * r, c.y + h * 0.35, c.z + sz * r, -sz * 0.1, 0.02, cx * 0.1);
                    }
                    for (LivingEntity e : Util.near(l, c, R, p)) {
                        Vec3 to = c.subtract(e.position());
                        Vec3 n = Util.flat(to);
                        e.push(n.x * 0.12, 0.06, n.z * 0.12);
                        e.hurtMarked = true;
                        Util.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 20, 2);
                        if (t % 12 == 0) Util.hurt(p, e, 2 * d);
                    }
                });
            }
            default -> {
                Set<UUID> hit = new HashSet<>();
                Util.sound(l, o, SoundEvents.GENERIC_SPLASH, 1.5f, 0.5f);
                Sched.loop(15, t -> {
                    double r = 2 + t;
                    Fx.ring(l, ModParticles.WATER_DROP, o.add(0, 0.4, 0), r, (int) (r * 5), 0.25);
                    Fx.ring(l, ModParticles.WATER_MIST, o.add(0, 0.8, 0), r, (int) (r * 2), 0.05);
                    for (LivingEntity e : Util.near(l, o, r + 1.5, p)) {
                        if (!hit.add(e.getUUID())) continue;
                        Util.hurt(p, e, 14);
                        Util.push(e, Util.dirFrom(o, e.position()), 1.8, 0.7);
                    }
                });
            }
        }
    }

    /* ============================ TERRA ============================ */
    private static void rocks(ServerLevel l, Vec3 c, double r, int n) {
        for (int i = 0; i < n; i++) {
            double ang = Util.rnd01() * Math.PI * 2, rr = Util.rnd01() * r;
            Vec3 q = c.add(Math.cos(ang) * rr, 0.4, Math.sin(ang) * rr);
            Fx.s(l, ModParticles.EARTH_ROCK, q, new Vec3(rnd(0.15), 0.25 + Util.rnd01() * 0.25, rnd(0.15)));
            Fx.s(l, ModParticles.EARTH_DUST, q, new Vec3(rnd(0.05), 0.08, rnd(0.05)));
        }
    }

    private static void earth(ServerPlayer p, int idx, int lv, double d, double a) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 f = Util.flat(p.getLookAngle()), o = p.position();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        switch (idx) {
            case 0 -> {
                Vec3 c = Util.aim(p, 7);
                Util.sound(l, c, SoundEvents.GRAVEL_BREAK, 1.2f, 0.6f);
                Sched.loop(8, t -> Fx.ring(l, ModParticles.EARTH_DUST, c.add(0, 0.3, 0), 2.8 * a * (1 - t / 10.0), 14, 0.02));
                Sched.later(8, () -> {
                    Util.sound(l, c, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1f, 0.6f);
                    rocks(l, c, 2.8 * a, 30 + 10 * lv);
                    Fx.ring(l, ModParticles.EARTH_DUST, c.add(0, 0.3, 0), 2.8 * a, 24, 0.05);
                    for (LivingEntity e : Util.near(l, c, 3.6 * a, p)) {
                        Util.hurt(p, e, 7 * d);
                        Util.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 60, 2);
                        Util.push(e, Util.dirFrom(c, e.position()), 0.6, 1.1);
                    }
                });
            }
            case 1 -> {
                Set<UUID> hit = new HashSet<>();
                int len = (int) Math.round(14 * a);
                Util.sound(l, o, SoundEvents.GRAVEL_BREAK, 1.2f, 0.5f);
                for (int i = 2; i <= len; i++) {
                    int k = i;
                    Sched.later(i, () -> {
                        Vec3 c = o.add(f.scale(k));
                        rocks(l, c, 1.6, 6);
                        for (LivingEntity e : Util.near(l, c, 2.5, p)) {
                            if (!hit.add(e.getUUID())) continue;
                            Util.hurt(p, e, 5 * d);
                            Util.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 50, 2);
                            Util.push(e, side, 0.4, 0.5);
                        }
                    });
                }
            }
            case 2 -> {
                Util.sound(l, o, SoundEvents.GRAVEL_BREAK, 1f, 0.7f);
                Util.launch(p, 1.4, 34, 1.6, 0.018, false,
                        pos -> {
                            for (int i = 0; i < 3 + lv; i++) {
                                Vec3 q = pos.add(rnd(0.5), rnd(0.5), rnd(0.5));
                                Fx.s(l, ModParticles.EARTH_ROCK, q, new Vec3(rnd(0.05), rnd(0.05), rnd(0.05)));
                            }
                            Fx.s(l, ModParticles.EARTH_DUST, pos, Vec3.ZERO);
                        },
                        (pos, e) -> {
                            Util.sound(l, pos, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1f, 0.6f);
                            rocks(l, pos, 3 * a, 36);
                            for (LivingEntity t : Util.near(l, pos, 3.8 * a, p)) {
                                Util.hurt(p, t, 8 * d);
                                Util.push(t, Util.dirFrom(pos, t.position()), 0.9, 0.9);
                            }
                        });
            }
            case 3 -> {
                double R = 12 * a;
                Util.sound(l, o, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1f, 0.4f);
                Sched.loop(60, t -> {
                    Vec3 c = p.position();
                    if (t % 3 == 0) rocks(l, c, R, 10);
                    if (t % 10 == 0) {
                        for (LivingEntity e : Util.near(l, c, R, p)) {
                            Util.hurt(p, e, 2 * d);
                            Util.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 2);
                            e.push(0, 0.35, 0);
                            e.hurtMarked = true;
                        }
                    }
                });
            }
            default -> {
                Vec3 c = Util.aim(p, 8);
                Util.sound(l, c, SoundEvents.DRAGON_FIREBALL_EXPLODE, 1.5f, 0.3f);
                Sched.loop(24, t -> {
                    double r = 1 + t * 0.35;
                    Fx.ring(l, ModParticles.EARTH_DUST, c.add(0, 0.3, 0), Math.min(r, 8), 28, 0.04);
                    rocks(l, c, 8, 8);
                    for (LivingEntity e : Util.near(l, c, 8, p)) {
                        Vec3 n = Util.flat(c.subtract(e.position()));
                        e.push(n.x * 0.1, -0.05, n.z * 0.1);
                        e.hurtMarked = true;
                        Util.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 40, 3);
                    }
                    if (t == 20) {
                        for (LivingEntity e : Util.near(l, c, 8, p)) {
                            Util.hurt(p, e, 16);
                            Util.push(e, Util.dirFrom(c, e.position()), 0.5, 1.0);
                        }
                    }
                });
            }
        }
    }

    /* ============================ AR ============================ */
    private static void air(ServerPlayer p, int idx, int lv, double d, double a) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 f = Util.flat(p.getLookAngle()), o = p.position();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        switch (idx) {
            case 0 -> {
                double R = 11 * a;
                Util.sound(l, o, SoundEvents.ENDER_DRAGON_FLAP, 1.2f, 1.3f);
                for (int i = 1; i <= R; i++) {
                    for (int n = 0; n < 4; n++) {
                        Vec3 q = o.add(f.scale(i)).add(rnd(i * 0.3) * side.x, 1 + rnd(0.7), rnd(i * 0.3) * side.z);
                        Fx.s(l, n % 2 == 0 ? ModParticles.AIR_STREAK : ModParticles.AIR_SWIRL, q, f.scale(0.4));
                    }
                }
                for (LivingEntity e : Util.near(l, o, R, p)) {
                    Vec3 dir = Util.dirFrom(o, e.position());
                    if (dir.x * f.x + dir.z * f.z < 0.55) continue;
                    Util.hurt(p, e, 2 * d);
                    Util.push(e, f, 2.6 * (0.8 + 0.2 * lv), 0.6);
                }
            }
            case 1 -> {
                Util.sound(l, o, SoundEvents.ENDER_DRAGON_FLAP, 1f, 1.5f);
                p.setDeltaMovement(f.x * (1.1 + 0.3 * lv), 0.9 + 0.2 * lv, f.z * (1.1 + 0.3 * lv));
                p.hurtMarked = true;
                p.fallDistance = 0;
                Util.effect(p, MobEffects.SLOW_FALLING, 100 + 40 * lv, 0);
                Sched.loop(12, t -> {
                    Vec3 c = p.position();
                    Fx.ring(l, ModParticles.AIR_SWIRL, c.add(0, 0.3, 0), 0.8 + t * 0.12, 12, -0.02);
                    Fx.s(l, ModParticles.AIR_STREAK, c.add(0, 0.5, 0), new Vec3(0, -0.1, 0));
                });
            }
            case 2 -> {
                double[] cx = {Util.aim(p, 7).x}, cz = {Util.aim(p, 7).z};
                double cy = p.getY();
                double R = 3.5 * a;
                Util.sound(l, Util.aim(p, 7), SoundEvents.ENDER_DRAGON_FLAP, 1.3f, 0.6f);
                Sched.loop(80 + 20 * lv, t -> {
                    cx[0] += f.x * 0.12; cz[0] += f.z * 0.12;
                    Vec3 c = new Vec3(cx[0], cy, cz[0]);
                    for (int h = 0; h < 9; h++) {
                        double ang = t * 0.6 + h * 0.7, r = 0.5 + h * 0.35 * a;
                        for (int s = 0; s < 2; s++) {
                            double an = ang + s * Math.PI;
                            Fx.s(l, ModParticles.AIR_SWIRL, c.x + Math.cos(an) * r, c.y + h * 0.8, c.z + Math.sin(an) * r, -Math.sin(an) * 0.3, 0.05, Math.cos(an) * 0.3);
                        }
                    }
                    for (LivingEntity e : Util.near(l, c.add(0, 3, 0), R + 3, p)) {
                        Vec3 n = Util.flat(c.subtract(e.position()));
                        e.push(n.x * 0.25, 0.55, n.z * 0.25);
                        e.hurtMarked = true;
                        if (t % 12 == 0) Util.hurt(p, e, 2 * d);
                    }
                });
            }
            case 3 -> {
                Util.sound(l, o, SoundEvents.ENDER_DRAGON_FLAP, 1f, 1.6f);
                int W = (int) Math.round(2 * a);
                Util.launch(p, 2.4, 28 * a, 1.8 * a, 0, true,
                        pos -> {
                            for (int w = -W; w <= W; w++)
                                Fx.s(l, ModParticles.AIR_STREAK, pos.add(side.scale(w * 0.5)), f.scale(0.1));
                        },
                        (pos, e) -> {
                            if (e == null) return;
                            Util.hurt(p, e, 7 * d);
                            Util.push(e, f, 0.8, 0.3);
                        });
            }
            default -> {
                Util.sound(l, o, SoundEvents.LIGHTNING_BOLT_THUNDER, 1f, 1f);
                Sched.loop(130, t -> {
                    Vec3 c = p.position();
                    if (t % 20 == 0) Util.effect(p, MobEffects.SLOW_FALLING, 40, 0);
                    for (int n = 0; n < 3; n++) {
                        for (int h = 0; h < 9; h++) {
                            double ang = t * 0.35 + n * (Math.PI * 2 / 3) + h * 0.3, r = 2 + h * 0.95;
                            Fx.s(l, ModParticles.AIR_SWIRL, c.x + Math.cos(ang) * r, c.y + h * 0.9, c.z + Math.sin(ang) * r, -Math.sin(ang) * 0.35, 0.03, Math.cos(ang) * 0.35);
                        }
                    }
                    if (t % 3 == 0) {
                        for (LivingEntity e : Util.near(l, c.add(0, 3, 0), 10, p)) {
                            Vec3 out = Util.dirFrom(c, e.position());
                            Vec3 tan = new Vec3(-out.z, 0, out.x);
                            e.push(out.x * 0.1 + tan.x * 0.3, 0.3, out.z * 0.1 + tan.z * 0.3);
                            e.hurtMarked = true;
                            if (t % 20 == 0) Util.hurt(p, e, 3);
                        }
                    }
                });
            }
        }
    }

    /* ============================ RAIO ============================ */
    private static void bolt(ServerLevel l, Vec3 v) {
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(l);
        if (b == null) return;
        b.moveTo(v.x, v.y, v.z);
        b.setVisualOnly(true);
        l.addFreshEntity(b);
        Fx.spread(l, ModParticles.LIGHTNING_SPARK, v.add(0, 0.5, 0), 14, 1.2, 0.25);
        Fx.spread(l, ModParticles.LIGHTNING_GLOW, v.add(0, 0.5, 0), 6, 0.8, 0.05);
    }

    private static void lightning(ServerPlayer p, int idx, int lv, double d, double a) {
        ServerLevel l = (ServerLevel) p.level();
        Vec3 f = Util.flat(p.getLookAngle()), o = p.position();
        Util.effect(p, MobEffects.FIRE_RESISTANCE, 120, 0);
        switch (idx) {
            case 0 -> {
                Vec3 c = Util.target(p, 30);
                for (int n = 0; n < lv; n++) {
                    Sched.later(n * 6, () -> {
                        bolt(l, c);
                        for (LivingEntity e : Util.near(l, c, 3 * a, p)) {
                            Util.hurt(p, e, 8 * d);
                            Util.push(e, Util.dirFrom(c, e.position()), 0.5, 0.5);
                        }
                    });
                }
            }
            case 1 -> {
                Vec3 t0 = Util.target(p, 30);
                List<LivingEntity> chain = new ArrayList<>();
                Set<UUID> seen = new HashSet<>();
                Vec3 from = t0;
                for (int j = 0; j < 3 + lv; j++) {
                    LivingEntity best = null; double bd = 1e9;
                    for (LivingEntity e : Util.near(l, from, j == 0 ? 8 : 8, p)) {
                        if (seen.contains(e.getUUID())) continue;
                        double dd = e.position().distanceToSqr(from);
                        if (dd < bd) { bd = dd; best = e; }
                    }
                    if (best == null) break;
                    seen.add(best.getUUID());
                    chain.add(best);
                    from = best.position().add(0, best.getBbHeight() / 2, 0);
                }
                Vec3 start = p.getEyePosition();
                Util.sound(l, o, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6f, 1.6f);
                for (int i = 0; i < chain.size(); i++) {
                    LivingEntity e = chain.get(i);
                    Vec3 prev = i == 0 ? start : chain.get(i - 1).position().add(0, chain.get(i - 1).getBbHeight() / 2, 0);
                    Sched.later(i * 3, () -> {
                        if (!e.isAlive()) return;
                        Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0);
                        Fx.line(l, ModParticles.LIGHTNING_SPARK, prev, to);
                        Fx.line(l, ModParticles.LIGHTNING_GLOW, prev, to);
                        Fx.spread(l, ModParticles.LIGHTNING_SPARK, to, 8, 0.4, 0.2);
                        Util.hurt(p, e, 6 * d);
                        Util.effect(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 1);
                    });
                }
                if (chain.isEmpty()) {
                    Vec3 end = start.add(p.getLookAngle().scale(10));
                    Fx.line(l, ModParticles.LIGHTNING_SPARK, start, end);
                }
            }
            case 2 -> {
                Set<UUID> hit = new HashSet<>();
                Util.sound(l, o, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.8f, 1.5f);
                p.setDeltaMovement(f.x * (1.5 + 0.3 * lv), 0.15, f.z * (1.5 + 0.3 * lv));
                p.hurtMarked = true;
                Sched.loop(8 + 2 * lv, t -> {
                    Vec3 c = p.position();
                    Fx.spread(l, ModParticles.LIGHTNING_SPARK, c.add(0, 0.9, 0), 5, 0.7, 0.15);
                    Fx.s(l, ModParticles.LIGHTNING_GLOW, c.add(0, 0.9, 0), Vec3.ZERO);
                    for (LivingEntity e : Util.near(l, c, 2.2, p)) {
                        if (!hit.add(e.getUUID())) continue;
                        Util.hurt(p, e, 6 * d);
                        Util.push(e, f, 0.8, 0.3);
                    }
                });
            }
            case 3 -> {
                Vec3 c = Util.target(p, 24);
                Sched.loop(100, t -> {
                    if (t % 10 != 0) return;
                    Vec3 q = c.add(rnd(8 * a), 0, rnd(8 * a));
                    bolt(l, q);
                    for (LivingEntity e : Util.near(l, q, 2.5, p)) Util.hurt(p, e, 7 * d);
                });
            }
            default -> {
                Util.sound(l, o, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5f, 0.6f);
                Sched.loop(40, t -> {
                    Fx.ring(l, ModParticles.LIGHTNING_SPARK, p.position().add(0, 0.3, 0), 1 + t * 0.3, 20, 0.05);
                    if (t % 2 != 0) return;
                    Vec3 q = p.position().add(rnd(14), 0, rnd(14));
                    bolt(l, q);
                    for (LivingEntity e : Util.near(l, q, 3, p)) Util.hurt(p, e, 15);
                });
            }
        }
    }
}
