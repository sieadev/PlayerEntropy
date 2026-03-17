package dev.siea.playerentropy;

import dev.siea.playerentropy.adapters.server.Server;
import dev.siea.playerentropy.source.EntropySource;
import dev.siea.playerentropy.pool.EntropyPool;
import dev.siea.playerentropy.random.PooledSecureRandom;

import java.nio.ByteBuffer;
import java.util.Random;

/**
 * PlayerEntropy is a player-facing random number generator that draws entropy
 * from server events and optionally from custom data sources.
 * <p>
 * All random methods consume entropy from the underlying {@link EntropyPool}, so
 * repeated calls do not reuse the same data and produce high-quality, hard-to-predict values.
 */
public class PlayerEntropy {
    /** The underlying entropy pool used to generate randomness. */
    private final EntropyPool pool;

    /** Random instance used for generating Gaussian (normal) values. */
    private final Random gaussianHelper = new Random();

    /** Shared pooled CSPRNG for "streaming" randomness use-cases. */
    private final PooledSecureRandom pooledRandom;

    /**
     * Private constructor to create a PlayerEntropy instance from a pool wrapper.
     *
     * @param poolWrapper The wrapper containing the entropy pool
     */
    private PlayerEntropy(PoolWrapper poolWrapper) {
        this.pool = poolWrapper.getPool();
        this.pooledRandom = new PooledSecureRandom(this.pool);
    }

    /**
     * Factory method to create a PlayerEntropy instance backed by a server.
     *
     * @param server The server providing event-driven entropy
     * @return A new PlayerEntropy instance
     */
    public static PlayerEntropy of(Server server) {
        return new PlayerEntropy(server);
    }

    /**
     * Generates a random integer between 0 (inclusive) and the specified bound (exclusive).
     *
     * @param bound The upper bound (exclusive)
     * @return A random integer
     */
    public int nextInt(int bound) {
        byte[] entropy = pool.consumeEntropy(8);
        long seed = ByteBuffer.wrap(entropy).getLong();
        return new Random(seed).nextInt(bound);
    }

    /**
     * Generates a random integer between the specified origin (inclusive) and bound (exclusive).
     *
     * @param origin The lower bound (inclusive)
     * @param bound  The upper bound (exclusive)
     * @return A random integer in the range [origin, bound)
     * @throws IllegalArgumentException if origin >= bound
     */
    public int nextInt(int origin, int bound) {
        if (origin >= bound) throw new IllegalArgumentException("origin must be less than bound");
        return origin + nextInt(bound - origin);
    }

    /**
     * Generates a random long value.
     *
     * @return A random long
     */
    public long nextLong() {
        byte[] entropy = pool.consumeEntropy(8);
        return ByteBuffer.wrap(entropy).getLong();
    }

    /**
     * Generates a random long between the specified origin (inclusive) and bound (exclusive).
     *
     * @param origin The lower bound (inclusive)
     * @param bound  The upper bound (exclusive)
     * @return A random long in the range [origin, bound)
     * @throws IllegalArgumentException if origin >= bound
     */
    public long nextLong(long origin, long bound) {
        if (origin >= bound) throw new IllegalArgumentException("origin must be less than bound");
        long range = bound - origin;
        long value = nextLong();
        return origin + (Math.abs(value) % range);
    }

    /**
     * Generates a random double between 0.0 (inclusive) and 1.0 (exclusive).
     *
     * @return A random double
     */
    public double nextDouble() {
        long bits = nextLong();
        return (bits >>> 11) * 0x1.0p-53;
    }

    /**
     * Generates a random float between 0.0 (inclusive) and 1.0 (exclusive).
     *
     * @return A random float
     */
    public float nextFloat() {
        return (float) nextDouble();
    }

    /**
     * Generates a random boolean value.
     *
     * @return true or false with roughly equal probability
     */
    public boolean nextBoolean() {
        return (nextLong() & 1L) != 0;
    }

    /**
     * Fills the provided byte array with random bytes from the entropy pool.
     *
     * @param bytes The array to fill with random bytes
     */
    public void nextBytes(byte[] bytes) {
        int offset = 0;
        while (offset < bytes.length) {
            byte[] entropy = pool.consumeEntropy(8);
            int length = Math.min(8, bytes.length - offset);
            System.arraycopy(entropy, 0, bytes, offset, length);
            offset += length;
        }
    }

    /**
     * Generates a normally-distributed (Gaussian) double value with mean 0 and standard deviation 1.
     * <p>
     * This method uses a {@link Random} instance seeded from the entropy pool.
     *
     * @return A normally-distributed random double
     */
    public double nextGaussian() {
        gaussianHelper.setSeed(nextLong());
        return gaussianHelper.nextGaussian();
    }

    /**
     * Injects additional entropy into the pool from a custom data source.
     *
     * @param entropySource The data source providing bytes to mix into the entropy pool
     */
    public void digest(EntropySource entropySource) {
        pool.digest(entropySource);
    }

    /**
     * Returns a CSPRNG seeded from the entropy pool.
     * <p>
     * The returned generator automatically reseeds itself from the pool periodically
     * and when the pool is sufficiently full, so it stays fresh without manual intervention.
     */
    public PooledSecureRandom random() {
        return pooledRandom;
    }

    public int poolSizeBytes() {
        return pool.sizeBytes();
    }

    public int poolMaxSizeBytes() {
        return pool.maxSizeBytes();
    }

    public double poolFillRatio() {
        return pool.fillRatio();
    }
}