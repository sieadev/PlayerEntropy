package dev.siea.playerentropylab.engine.tests.visual;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import dev.siea.playerentropylab.gui.RngSource;
import dev.siea.playerentropylab.engine.tests.LabTest;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

public final class BrownianCloudTest extends LabTest {
    @Override
    public String key() {
        return "brownian_cloud";
    }

    @Override
    public String displayName() {
        return "Brownian cloud";
    }

    @Override
    public BukkitRunnable start(PlayerEntropyLabEngine engine, org.bukkit.entity.Player player, boolean compare) {
        Location origin = player.getLocation().clone().add(0, 1.0, 0);
        int ticks = 30 * 20;

        int nPerRng = compare ? 28 : 40;
        double stepSigma = 0.18;

        RngSource pe = engine.rngPlayerEntropy();
        RngSource jr = compare ? engine.rngJava(player) : null;

        Location[] pePts = new Location[nPerRng];
        Location[] jrPts = compare ? new Location[nPerRng] : null;

        for (int i = 0; i < nPerRng; i++) {
            pePts[i] = origin.clone();
            if (jrPts != null) jrPts[i] = origin.clone();
        }

        return new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                if (t++ >= ticks) {
                    cancel();
                    player.sendMessage("§aBrownian cloud finished.");
                    return;
                }

                World w = origin.getWorld();
                if (w == null) return;

                for (Location p : pePts) {
                    engine.gaussianStep(pe, p, stepSigma);
                    engine.spawnDot(w, p, Color.AQUA);
                }

                if (jr != null && jrPts != null) {
                    for (Location p : jrPts) {
                        engine.gaussianStep(jr, p, stepSigma);
                        engine.spawnDot(w, p, Color.RED);
                    }
                }
            }
        };
    }
}

