package dev.siea.playerentropylab.engine.tests;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public abstract class LabTest {
    public abstract String key();

    public abstract String displayName();

    /**
     * Planned duration for the test run (in ticks).
     */
    public abstract int durationTicks();

    /**
     * Estimated PlayerEntropy bytes consumed per tick by this test.
     * <p>
     * This is an estimate used for UI and warnings; it does not include any Java Random usage.
     */
    public abstract int estimatedBytesPerTick(boolean compare);

    public long estimatedBytesTotal(boolean compare) {
        return (long) durationTicks() * (long) estimatedBytesPerTick(compare);
    }

    public abstract BukkitRunnable start(PlayerEntropyLabEngine engine, Player player, boolean compare);
}

