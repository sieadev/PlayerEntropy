package dev.siea.playerentropylab.engine.tests;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class RunningTestsRegistry {
    private final Map<Integer, RunningTest> running = new ConcurrentHashMap<>();

    public RunningTest register(Player player, LabTest test, boolean compare, BukkitRunnable runnable) {
        int id = allocateId();
        RunningTest rt = new RunningTest(id, player.getUniqueId(), player.getName(), test.key(), test.displayName(), compare, Instant.now(), runnable);
        running.put(id, rt);
        return rt;
    }

    public Optional<RunningTest> get(int id) {
        return Optional.ofNullable(running.get(id));
    }

    public Collection<RunningTest> all() {
        running.entrySet().removeIf(e -> e.getValue().runnable().isCancelled());
        return running.values();
    }

    public boolean stop(int id) {
        RunningTest rt = running.remove(id);
        if (rt == null) return false;
        rt.runnable().cancel();
        return true;
    }

    public void cleanupIfEnded(int id) {
        RunningTest rt = running.get(id);
        if (rt == null) return;
        if (rt.runnable().isCancelled()) running.remove(id);
    }

    private int allocateId() {
        for (int attempt = 0; attempt < 50; attempt++) {
            int id = ThreadLocalRandom.current().nextInt(0, 10000);
            if (!running.containsKey(id)) return id;
        }
        // Extremely unlikely fallback: scan for an empty slot.
        for (int id = 0; id < 10000; id++) {
            if (!running.containsKey(id)) return id;
        }
        throw new IllegalStateException("No free test IDs available");
    }
}

