package dev.siea.playerentropy.random;

import dev.siea.playerentropy.pool.EntropyPool;

import java.security.SecureRandom;
import java.util.Objects;

/**
 * A CSPRNG seeded from an {@link EntropyPool} and periodically reseeded from it.
 * <p>
 * This keeps the generator "fresh" without callers needing to manage reseeding.
 */
public final class PooledSecureRandom {
    private static final int RESEED_BYTES = 32;

    // Reseed at least every 10s, or opportunistically when pool is "full enough"
    private static final long RESEED_INTERVAL_MS = 10_000L;
    private static final long MIN_RESEED_GAP_MS = 2_000L;
    private static final double POOL_FILL_RESEED_THRESHOLD = 0.80;
    private static final long CALLS_BEFORE_RESEED = 4096;

    private final EntropyPool pool;
    private final SecureRandom rng = new SecureRandom();

    private volatile long lastReseedAtMs = 0L;
    private long callsSinceReseed = 0L;

    public PooledSecureRandom(EntropyPool pool) {
        this.pool = Objects.requireNonNull(pool, "pool");
        reseed();
    }

    public double nextDouble() {
        ensureReseed();
        return rng.nextDouble();
    }

    public int nextInt(int bound) {
        ensureReseed();
        return rng.nextInt(bound);
    }

    public long nextLong() {
        ensureReseed();
        return rng.nextLong();
    }

    public void nextBytes(byte[] out) {
        ensureReseed();
        rng.nextBytes(out);
    }

    private void ensureReseed() {
        callsSinceReseed++;
        if (callsSinceReseed >= CALLS_BEFORE_RESEED) {
            synchronized (this) {
                if (callsSinceReseed >= CALLS_BEFORE_RESEED) reseed();
            }
            return;
        }

        long now = System.currentTimeMillis();
        long age = now - lastReseedAtMs;

        if (age >= RESEED_INTERVAL_MS) {
            synchronized (this) {
                if (System.currentTimeMillis() - lastReseedAtMs >= RESEED_INTERVAL_MS) reseed();
            }
            return;
        }

        if (age >= MIN_RESEED_GAP_MS && pool.fillRatio() >= POOL_FILL_RESEED_THRESHOLD) {
            synchronized (this) {
                long now2 = System.currentTimeMillis();
                long age2 = now2 - lastReseedAtMs;
                if (age2 >= MIN_RESEED_GAP_MS && pool.fillRatio() >= POOL_FILL_RESEED_THRESHOLD) reseed();
            }
        }
    }

    private void reseed() {
        byte[] seed = pool.consumeEntropy(RESEED_BYTES);
        rng.setSeed(seed);
        lastReseedAtMs = System.currentTimeMillis();
        callsSinceReseed = 0L;
    }
}

