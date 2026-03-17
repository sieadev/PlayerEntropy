package dev.siea.playerentropylab.ui;

import dev.siea.playerentropylab.PlayerEntropyLab;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PoolSizeBossBarOverlay {
    private final PlayerEntropyLab plugin;
    private final Map<UUID, BossBar> bars = new ConcurrentHashMap<>();

    public PoolSizeBossBarOverlay(PlayerEntropyLab plugin) {
        this.plugin = plugin;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (bars.isEmpty()) return;

                int cur = plugin.entropy().poolSizeBytes();
                int max = plugin.entropy().poolMaxSizeBytes();
                double ratio = plugin.entropy().poolFillRatio();
                double pct = ratio * 100.0;

                String title = "§ePlayerEntropy pool §8→ §a" + cur + "§7/§a" + max + "§7 bytes §8(§f" +
                        String.format(Locale.ROOT, "%.1f", pct) + "%§8)";

                double progress = Math.max(0.0, Math.min(1.0, ratio));
                BarColor color = progress >= 0.75 ? BarColor.GREEN : (progress >= 0.35 ? BarColor.YELLOW : BarColor.RED);

                for (var it = bars.entrySet().iterator(); it.hasNext(); ) {
                    var entry = it.next();
                    Player p = Bukkit.getPlayer(entry.getKey());
                    if (p == null || !p.isOnline()) {
                        entry.getValue().removeAll();
                        it.remove();
                        continue;
                    }
                    BossBar bar = entry.getValue();
                    bar.setTitle(title);
                    bar.setProgress(progress);
                    bar.setColor(color);
                }
            }
        }.runTaskTimer(plugin, 0L, 10L); // 2x per second
    }

    public boolean isEnabled(Player player) {
        return bars.containsKey(player.getUniqueId());
    }

    public void setEnabled(Player player, boolean on) {
        UUID id = player.getUniqueId();
        if (on) {
            bars.computeIfAbsent(id, uuid -> {
                BossBar bar = Bukkit.createBossBar("§ePlayerEntropy pool", BarColor.YELLOW, BarStyle.SOLID);
                bar.addPlayer(player);
                bar.setVisible(true);
                return bar;
            }).addPlayer(player);
        } else {
            BossBar bar = bars.remove(id);
            if (bar != null) {
                bar.removeAll();
            }
        }
    }

    public void toggle(Player player) {
        setEnabled(player, !isEnabled(player));
    }
}

