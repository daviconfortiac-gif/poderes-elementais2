package com.poderes.elementais;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/** Agendador simples: tarefas rodam a cada tick do servidor. */
public final class Sched {
    private static final List<BooleanSupplier> tasks = new ArrayList<>();
    private static final List<BooleanSupplier> pending = new ArrayList<>();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tasks.addAll(pending);
            pending.clear();
            tasks.removeIf(t -> {
                try { return t.getAsBoolean(); } catch (Exception e) { return true; }
            });
        });
    }

    /** roda todo tick ate retornar true */
    public static void every(BooleanSupplier t) { pending.add(t); }

    /** roda f(0), f(1) ... f(total-1), um por tick */
    public static void loop(int total, IntConsumer f) {
        int[] i = {0};
        every(() -> { f.accept(i[0]++); return i[0] >= total; });
    }

    public static void later(int delay, Runnable r) {
        int[] i = {0};
        every(() -> { if (++i[0] >= delay) { r.run(); return true; } return false; });
    }
}
