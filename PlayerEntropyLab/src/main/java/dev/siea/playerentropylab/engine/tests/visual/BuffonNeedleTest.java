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

public final class BuffonNeedleTest extends LabTest {
    private static final int DROPS_PER_TICK = 4;
    private static final int TICKS = 30 * 20;

    @Override
    public String key() {
        return "buffon";
    }

    @Override
    public String displayName() {
        return "Buffon’s Needle";
    }

    @Override
    public int durationTicks() {
        return TICKS;
    }

    @Override
    public int estimatedBytesPerTick(boolean compare) {
        // Per drop: cx, cz, theta => 3 doubles => 24 bytes
        return DROPS_PER_TICK * 24;
    }

    @Override
    public BukkitRunnable start(PlayerEntropyLabEngine engine, org.bukkit.entity.Player player, boolean compare) {
        Location base = player.getLocation().clone();
        base.setY(base.getY() + 0.05);

        double spacing = 1.6;
        double needleLen = 1.0;

        RngSource pe = engine.rngPlayerEntropy();
        RngSource jr = compare ? engine.rngJava(player) : null;

        return new BukkitRunnable() {
            long peCross = 0;
            long peTotal = 0;
            long jrCross = 0;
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
                    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText("§aBuffon finished."));
                    return;
                }

                World w = base.getWorld();
                if (w == null) return;

                engine.drawParallelLines(w, base, spacing, 10, Color.fromRGB(60, 60, 60));

                for (int i = 0; i < DROPS_PER_TICK; i++) {
                    boolean peCrossed = engine.dropNeedle(w, base, spacing, needleLen, pe, Color.AQUA);
                    peTotal++;
                    if (peCrossed) peCross++;

                    if (jr != null) {
                        boolean jrCrossed2 = engine.dropNeedle(w, base, spacing, needleLen, jr, Color.RED);
                        jrTotal++;
                        if (jrCrossed2) jrCross++;
                    }
                }

                double pePi = engine.estimatePiBuffon(needleLen, spacing, peTotal, peCross);
                if (jr != null) {
                    double jrPi = engine.estimatePiBuffon(needleLen, spacing, jrTotal, jrCross);
                    player.spigot().sendMessage(
                            ChatMessageType.ACTION_BAR,
                            TextComponent.fromLegacyText("§7π ≈ §b" + engine.shortNum(pePi) + " §8| §c" + engine.shortNum(jrPi) + " §8(needles: " + peTotal + ")")
                    );
                } else {
                    player.spigot().sendMessage(
                            ChatMessageType.ACTION_BAR,
                            TextComponent.fromLegacyText("§7π ≈ §b" + engine.shortNum(pePi) + " §8(needles: " + peTotal + ")")
                    );
                }
            }
        };
    }
}

