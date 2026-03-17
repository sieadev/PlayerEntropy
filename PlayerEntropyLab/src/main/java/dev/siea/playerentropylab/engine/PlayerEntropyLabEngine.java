package dev.siea.playerentropylab.engine;

import dev.siea.playerentropy.PlayerEntropy;
import dev.siea.playerentropylab.PlayerEntropyLab;
import dev.siea.playerentropylab.gui.RngSource;
import dev.siea.playerentropylab.engine.tests.LabTest;
import dev.siea.playerentropylab.engine.tests.RunningTest;
import dev.siea.playerentropylab.engine.tests.RunningTestsRegistry;
import dev.siea.playerentropylab.engine.tests.TestCatalogue;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HexFormat;
import java.util.Random;

public class PlayerEntropyLabEngine {
    private final PlayerEntropyLab plugin;
    private final RunningTestsRegistry running;
    private final TestCatalogue catalogue;

    public PlayerEntropyLabEngine(PlayerEntropyLab plugin, RunningTestsRegistry running, TestCatalogue catalogue) {
        this.plugin = plugin;
        this.running = running;
        this.catalogue = catalogue;
    }

    public void testNextInt(Player player, int bound) {
        int v = entropy().nextInt(bound);
        player.sendMessage("§8§m----------------------------------------");
        player.sendMessage("§6§lPlayerEntropyLab §7Test");
        player.sendMessage("§enextInt(" + bound + ") §8→ §a" + v);
        player.sendMessage("§8§m----------------------------------------");
    }

    public void compareNextInt(Player player, int bound) {
        int pe = entropy().nextInt(bound);
        int jr = javaRandom(player).nextInt(bound);
        player.sendMessage("§8§m----------------------------------------");
        player.sendMessage("§6§lPlayerEntropyLab §7Compare");
        player.sendMessage("§eBound §f" + bound);
        player.sendMessage("§bPlayerEntropy §8→ §a" + pe);
        player.sendMessage("§cJava Random §8→ §a" + jr);
        player.sendMessage("§8§m----------------------------------------");
    }

    public void testNextGaussian(Player player) {
        double v = entropy().nextGaussian();
        player.sendMessage("§8§m----------------------------------------");
        player.sendMessage("§6§lPlayerEntropyLab §7Test");
        player.sendMessage("§enextGaussian() §8→ §a" + v);
        player.sendMessage("§8§m----------------------------------------");
    }

    public void compareNextGaussian(Player player) {
        double pe = entropy().nextGaussian();
        double jr = javaRandom(player).nextGaussian();
        player.sendMessage("§8§m----------------------------------------");
        player.sendMessage("§6§lPlayerEntropyLab §7Compare");
        player.sendMessage("§bPlayerEntropy §8→ §a" + pe);
        player.sendMessage("§cJava Random §8→ §a" + jr);
        player.sendMessage("§8§m----------------------------------------");
    }

    public void testNextBytes(Player player, int byteCount) {
        byte[] out = new byte[byteCount];
        entropy().nextBytes(out);

        String hex = HexFormat.of().withUpperCase().formatHex(out);
        if (hex.length() > 64) {
            hex = hex.substring(0, 64) + "…";
        }

        player.sendMessage("§8§m----------------------------------------");
        player.sendMessage("§6§lPlayerEntropyLab §7Test");
        player.sendMessage("§enextBytes(" + byteCount + ") §8→ §7" + hex);
        player.sendMessage("§8§m----------------------------------------");
    }

    public void compareNextBytes(Player player, int byteCount) {
        byte[] peOut = new byte[byteCount];
        byte[] jrOut = new byte[byteCount];
        entropy().nextBytes(peOut);
        javaRandom(player).nextBytes(jrOut);

        String peHex = HexFormat.of().withUpperCase().formatHex(peOut);
        String jrHex = HexFormat.of().withUpperCase().formatHex(jrOut);
        if (peHex.length() > 64) peHex = peHex.substring(0, 64) + "…";
        if (jrHex.length() > 64) jrHex = jrHex.substring(0, 64) + "…";

        player.sendMessage("§8§m----------------------------------------");
        player.sendMessage("§6§lPlayerEntropyLab §7Compare");
        player.sendMessage("§eBytes §f" + byteCount);
        player.sendMessage("§bPlayerEntropy §8→ §7" + peHex);
        player.sendMessage("§cJava Random §8→ §7" + jrHex);
        player.sendMessage("§8§m----------------------------------------");
    }

    public RunningTest startTest(Player player, String testKey, boolean compare) {
        LabTest test = catalogue.get(testKey).orElseThrow(() -> new IllegalArgumentException("Unknown test: " + testKey));
        int bytesPerTick = test.estimatedBytesPerTick(compare);
        long totalBytes = test.estimatedBytesTotal(compare);
        int poolNow = plugin.entropy().poolSizeBytes();

        BukkitRunnable runnable = test.start(this, player, compare);
        RunningTest rt = running.register(player, test, compare, runnable);
        runnable.runTaskTimer(plugin, 0L, 1L);
        player.sendMessage("§7Started §e" + test.displayName() + "§7 as §f#" + rt.id4() + (compare ? " §8(§ccompare§8)" : ""));
        player.sendMessage("§7Cost §8→ §e~" + bytesPerTick + "§7 B/tick §8(§e~" + totalBytes + "§7 B total§8)");
        if (poolNow < bytesPerTick) {
            player.sendMessage("§cWarning: pool has §f" + poolNow + "§c bytes; this test needs ~§f" + bytesPerTick + "§c bytes/tick. Expect SecureRandom fallback.");
        }
        return rt;
    }

    public boolean stopById(int id) {
        return running.stop(id);
    }

    public RunningTestsRegistry running() {
        return running;
    }

    public TestCatalogue catalogue() {
        return catalogue;
    }

    private PlayerEntropy entropy() {
        return plugin.entropy();
    }

    private Random javaRandom(Player player) {
        // Stable per-player seed (good for repeatable comparisons session-to-session)
        long seed = player.getUniqueId().getMostSignificantBits() ^ player.getUniqueId().getLeastSignificantBits();
        return new Random(seed);
    }

    public RngSource rngPlayerEntropy() {
        PlayerEntropy pe = entropy();
        return new RngSource() {
            @Override
            public double nextDouble() {
                return pe.random().nextDouble();
            }

            @Override
            public int nextInt(int bound) {
                return pe.random().nextInt(bound);
            }

            @Override
            public long nextLong() {
                return pe.random().nextLong();
            }

            @Override
            public void nextBytes(byte[] out) {
                pe.random().nextBytes(out);
            }
        };
    }

    public RngSource rngJava(Player player) {
        Random r = javaRandom(player);
        return new RngSource() {
            @Override
            public double nextDouble() {
                return r.nextDouble();
            }

            @Override
            public int nextInt(int bound) {
                return r.nextInt(bound);
            }

            @Override
            public long nextLong() {
                return r.nextLong();
            }

            @Override
            public void nextBytes(byte[] out) {
                r.nextBytes(out);
            }
        };
    }

    public void spawnDot(World w, Location at, Color color) {
        w.spawnParticle(
                Particle.DUST,
                at,
                1,
                0, 0, 0,
                0,
                new Particle.DustOptions(color, 1.1f)
        );
    }

    public void spawnLine(World w, Location a, Location b, Color color, double step) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double dz = b.getZ() - a.getZ();
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int points = Math.max(2, (int) Math.ceil(len / step));
        for (int i = 0; i <= points; i++) {
            double t = (double) i / (double) points;
            Location p = a.clone().add(dx * t, dy * t, dz * t);
            spawnDot(w, p, color);
        }
    }

    public void drawParallelLines(World w, Location center, double spacing, int halfCount, Color color) {
        double baseZ = center.getZ();
        double baseX = center.getX();
        double y = center.getY();
        double len = 6.5;

        for (int i = -halfCount; i <= halfCount; i++) {
            double z = snapToGrid(baseZ, spacing) + i * spacing;
            Location a = new Location(w, baseX - len, y, z);
            Location b = new Location(w, baseX + len, y, z);
            spawnLine(w, a, b, color, 0.35);
        }
    }

    private double snapToGrid(double value, double spacing) {
        return Math.floor(value / spacing) * spacing;
    }

    public boolean dropNeedle(World w, Location center, double spacing, double needleLen, RngSource rng, Color color) {
        double range = 6.0;
        double cx = center.getX() + (rng.nextDouble() * 2 - 1) * range;
        double cz = center.getZ() + (rng.nextDouble() * 2 - 1) * range;
        double theta = rng.nextDouble() * Math.PI;

        double dx = Math.cos(theta) * (needleLen / 2.0);
        double dz = Math.sin(theta) * (needleLen / 2.0);

        double z1 = cz - dz;
        double z2 = cz + dz;

        long strip1 = (long) Math.floor(z1 / spacing);
        long strip2 = (long) Math.floor(z2 / spacing);
        boolean cross = strip1 != strip2;

        Location a = new Location(w, cx - dx, center.getY() + 0.02, z1);
        Location b = new Location(w, cx + dx, center.getY() + 0.02, z2);
        spawnLine(w, a, b, color, 0.18);
        return cross;
    }

    public double estimatePiBuffon(double L, double t, long total, long crossed) {
        if (crossed <= 0 || total <= 0) return Double.NaN;
        return (2.0 * L * (double) total) / (t * (double) crossed);
    }

    public void step(RngSource rng, Location pos, double step) {
        double ang = rng.nextDouble() * Math.PI * 2.0;
        pos.add(Math.cos(ang) * step, 0, Math.sin(ang) * step);
    }

    public void levyStep(RngSource rng, Location pos, double alpha, double min, double max) {
        double u = Math.max(1e-9, 1.0 - rng.nextDouble());
        double len = min * Math.pow(u, -1.0 / alpha);
        if (len > max) len = max;
        double ang = rng.nextDouble() * Math.PI * 2.0;
        pos.add(Math.cos(ang) * len, 0, Math.sin(ang) * len);
    }

    public void gaussianStep(RngSource rng, Location pos, double sigma) {
        double gx = gaussian01(rng) * sigma;
        double gz = gaussian01(rng) * sigma;
        pos.add(gx, 0, gz);
    }

    private double gaussian01(RngSource rng) {
        // Box–Muller
        double u1 = Math.max(1e-12, rng.nextDouble());
        double u2 = rng.nextDouble();
        return Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2);
    }

    public String shortNum(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return "…";
        return String.format(java.util.Locale.ROOT, "%.5f", v);
    }
}
