package dev.siea.playerentropylab.engine.tests;

import org.bukkit.scheduler.BukkitRunnable;

import java.time.Instant;
import java.util.UUID;

public record RunningTest(
        int id,
        UUID playerId,
        String playerName,
        String testKey,
        String testName,
        boolean compare,
        Instant startedAt,
        BukkitRunnable runnable
) {
    public String id4() {
        return String.format(java.util.Locale.ROOT, "%04d", id);
    }
}

