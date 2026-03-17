package dev.siea.playerentropylab.engine.tests.visual;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import dev.siea.playerentropylab.gui.RngSource;
import dev.siea.playerentropylab.engine.tests.LabTest;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

public final class LevyFlightTest extends LabTest {
    private static final int TICKS = 30 * 20;

    @Override
    public String key() {
        return "levy_flight";
    }

    @Override
    public String displayName() {
        return "Lévy flight";
    }

    @Override
    public int durationTicks() {
        return TICKS;
    }

    @Override
    public int estimatedBytesPerTick(boolean compare) {
        // levyStep() uses u + ang => 2 doubles => 16 bytes
        return 16;
    }

    @Override
    public BukkitRunnable start(PlayerEntropyLabEngine engine, org.bukkit.entity.Player player, boolean compare) {
        Location origin = player.getLocation().clone().add(0, 1.2, 0);

        RngSource pe = engine.rngPlayerEntropy();
        RngSource jr = compare ? engine.rngJava(player) : null;

        Location pePos = origin.clone().add(-1.2, 0, 0);
        Location jrPos = origin.clone().add(1.2, 0, 0);

        double alpha = 1.4;
        double min = 0.25;
        double max = 6.0;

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
                    player.sendMessage("§aLévy flight finished.");
                    return;
                }

                World w = origin.getWorld();
                if (w == null) return;

                engine.levyStep(pe, pePos, alpha, min, max);
                engine.spawnDot(w, pePos, Color.fromRGB(120, 255, 255));

                if (jr != null) {
                    engine.levyStep(jr, jrPos, alpha, min, max);
                    engine.spawnDot(w, jrPos, Color.fromRGB(255, 120, 120));
                }
            }
        };
    }
}

