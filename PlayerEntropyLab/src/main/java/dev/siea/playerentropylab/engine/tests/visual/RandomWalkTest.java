package dev.siea.playerentropylab.engine.tests.visual;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import dev.siea.playerentropylab.gui.RngSource;
import dev.siea.playerentropylab.engine.tests.LabTest;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

public final class RandomWalkTest extends LabTest {
    private static final int TICKS = 30 * 20;

    @Override
    public String key() {
        return "random_walk";
    }

    @Override
    public String displayName() {
        return "Random walk";
    }

    @Override
    public int durationTicks() {
        return TICKS;
    }

    @Override
    public int estimatedBytesPerTick(boolean compare) {
        // step() uses 1 double for angle => 8 bytes
        return 8;
    }

    @Override
    public BukkitRunnable start(PlayerEntropyLabEngine engine, org.bukkit.entity.Player player, boolean compare) {
        Location origin = player.getLocation().clone().add(0, 1.0, 0);

        RngSource pe = engine.rngPlayerEntropy();
        RngSource jr = compare ? engine.rngJava(player) : null;

        Location pePos = origin.clone().add(-1.2, 0, 0);
        Location jrPos = origin.clone().add(1.2, 0, 0);

        return new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                if (t++ >= TICKS) {
                    cancel();
                    player.sendMessage("§aRandom walk finished.");
                    return;
                }

                World w = origin.getWorld();
                if (w == null) return;

                engine.step(pe, pePos, 0.35);
                engine.spawnDot(w, pePos, Color.AQUA);

                if (jr != null) {
                    engine.step(jr, jrPos, 0.35);
                    engine.spawnDot(w, jrPos, Color.RED);
                }
            }
        };
    }
}

