package dev.siea.playerentropylab.engine.tests.visual;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import dev.siea.playerentropylab.gui.RngSource;
import dev.siea.playerentropylab.engine.tests.LabTest;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

public final class MonteCarloPiTest extends LabTest {
    private static final int SAMPLES_PER_TICK = 18;
    private static final int TICKS = 30 * 20;

    @Override
    public String key() {
        return "montecarlo_pi";
    }

    @Override
    public String displayName() {
        return "Monte Carlo π";
    }

    @Override
    public int durationTicks() {
        return TICKS;
    }

    @Override
    public int estimatedBytesPerTick(boolean compare) {
        // Per sample: x,z => 2 doubles => 2 * nextLong(8) = 16 bytes
        return SAMPLES_PER_TICK * 16;
    }

    @Override
    public BukkitRunnable start(PlayerEntropyLabEngine engine, org.bukkit.entity.Player player, boolean compare) {
        Location origin = player.getLocation().clone().add(0, 1.0, 0);
        double radius = 2.5;

        RngSource pe = engine.rngPlayerEntropy();
        RngSource jr = compare ? engine.rngJava(player) : null;

        return new BukkitRunnable() {
            long peInside = 0;
            long peTotal = 0;
            long jrInside = 0;
            long jrTotal = 0;
            int t = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }
                if (t++ >= TICKS) {
                    cancel();
                    player.sendMessage("§aMonte Carlo π finished.");
                    return;
                }

                World w = origin.getWorld();
                if (w == null) return;

                for (int i = 0; i < SAMPLES_PER_TICK; i++) {
                    double x = (pe.nextDouble() * 2 - 1) * radius;
                    double z = (pe.nextDouble() * 2 - 1) * radius;
                    boolean inside = x * x + z * z <= radius * radius;
                    peTotal++;
                    if (inside) peInside++;
                    engine.spawnDot(w, origin.clone().add(x, 0, z), inside ? Color.AQUA : Color.fromRGB(0, 80, 80));

                    if (jr != null) {
                        double x2 = (jr.nextDouble() * 2 - 1) * radius;
                        double z2 = (jr.nextDouble() * 2 - 1) * radius;
                        boolean inside2 = x2 * x2 + z2 * z2 <= radius * radius;
                        jrTotal++;
                        if (inside2) jrInside++;
                        engine.spawnDot(w, origin.clone().add(x2, 0.05, z2), inside2 ? Color.RED : Color.fromRGB(110, 10, 10));
                    }
                }

                double pePi = 4.0 * ((double) peInside / (double) peTotal);
                if (jr != null) {
                    double jrPi = 4.0 * ((double) jrInside / (double) jrTotal);
                    player.spigot().sendMessage(
                            ChatMessageType.ACTION_BAR,
                            TextComponent.fromLegacyText("§7π ≈ §b" + engine.shortNum(pePi) + " §8| §c" + engine.shortNum(jrPi) + " §8(samples: " + peTotal + ")")
                    );
                } else {
                    player.spigot().sendMessage(
                            ChatMessageType.ACTION_BAR,
                            TextComponent.fromLegacyText("§7π ≈ §b" + engine.shortNum(pePi) + " §8(samples: " + peTotal + ")")
                    );
                }
            }
        };
    }
}

