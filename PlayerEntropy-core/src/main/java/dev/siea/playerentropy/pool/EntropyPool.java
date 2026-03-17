package dev.siea.playerentropy.pool;

import dev.siea.playerentropy.adapters.event.EntropyEvent;
import dev.siea.playerentropy.adapters.listener.EntropyListener;
import dev.siea.playerentropy.source.EntropySource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * EntropyPool collects raw entropy from player events and processes it
 * into a high-quality, cryptographically-inspired entropy pool.
 * <p>
 * Incoming events are serialized and hashed using SHA-256 to remove patterns.
 * The resulting bytes are then XOR-mixed into the existing pool to evenly
 * distribute entropy. The pool has a bounded size to prevent unbounded growth.
 * <p>
 * The pool is thread-safe for both adding entropy and consuming bytes.
 * PlayerRandom or other consumers can retrieve entropy using {@link #consumeEntropy(int)}.
 */
public class EntropyPool extends EntropyListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(EntropyPool.class);

    /** Maximum number of bytes to store in the pool. Older bytes are discarded when exceeded. */
    private final int maxPoolSizeBytes;

    /** Internal byte buffer storing the entropy pool. */
    private final ByteArrayOutputStream poolData = new ByteArrayOutputStream();

    public EntropyPool() {
        this(4096);
    }

    public EntropyPool(int maxPoolSizeBytes) {
        if (maxPoolSizeBytes < 32) throw new IllegalArgumentException("maxPoolSizeBytes must be >= 32");
        this.maxPoolSizeBytes = maxPoolSizeBytes;
    }

    /**
     * Called when a new event occurs. Serializes and mixes the event into the pool.
     *
     * @param event The entropy event to process
     */
    @Override
    public void onEvent(EntropyEvent event) {
        byte[] data = event.serialize();
        mixIntoPool(data);
    }

    /**
     * Adds custom entropy to the pool from an arbitrary data source.
     * <p>
     * The {@link EntropySource} object is serialized into bytes and then
     * mixed into the internal entropy pool using SHA-256 hashing
     * followed by XOR rolling. This allows users to inject additional
     * unpredictable data beyond standard player events.
     * <p>
     * This method is thread-safe and can be called concurrently with
     * other event-driven entropy additions.
     *
     * @param source The data source to serialize and add to the entropy pool
     */
    public void digest(EntropySource source) {
        byte[] data = source.serialize();
        mixIntoPool(data);
    }

    /**
     * Mixes raw bytes into the pool using SHA-256 hashing followed by XOR rolling.
     * This improves the quality of entropy and spreads it across the pool.
     *
     * @param data The raw bytes to mix into the pool
     */
    private void mixIntoPool(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(data);

            synchronized (poolData) {
                byte[] current = poolData.toByteArray();

                // Grow the pool by appending new hashed bytes until full.
                if (current.length < maxPoolSizeBytes) {
                    int appendLen = Math.min(hashed.length, maxPoolSizeBytes - current.length);
                    byte[] expanded = Arrays.copyOf(current, current.length + appendLen);
                    System.arraycopy(hashed, 0, expanded, current.length, appendLen);
                    current = expanded;
                }

                // Diffuse the new entropy across the entire pool.
                // Use a shifting offset so repeated events don't always touch the same indices.
                int offset = current.length == 0 ? 0 : (hashed[0] & 0xFF) % current.length;
                for (int i = 0; i < hashed.length; i++) {
                    int poolIndex = (offset + i) % current.length;
                    current[poolIndex] ^= hashed[i];
                }

                // Trim to max size (should only matter if MAX_POOL_SIZE changes).
                if (current.length > maxPoolSizeBytes) {
                    current = Arrays.copyOfRange(current, current.length - maxPoolSizeBytes, current.length);
                }

                poolData.reset();
                poolData.write(current, 0, current.length);
            }
        } catch (NoSuchAlgorithmException ignored) {
            // SHA-256 is guaranteed to exist in Java; if it does not, you have other problems
        }
    }

    /**
     * Consumes a number of bytes from the pool and removes them.
     * If there is not enough entropy, the remaining bytes are generated
     * using SecureRandom and a warning is logged.
     *
     * @param length The number of bytes to consume
     * @return A byte array containing exactly {@code length} bytes of entropy
     */
    public byte[] consumeEntropy(int length) {
        synchronized (poolData) {
            byte[] full = poolData.toByteArray();
            int available = full.length;

            byte[] result = new byte[length];

            int toCopy = Math.min(length, available);
            System.arraycopy(full, 0, result, 0, toCopy);

            byte[] remaining = Arrays.copyOfRange(full, toCopy, full.length);
            poolData.reset();
            try { poolData.write(remaining); } catch (IOException ignored) {}

            if (toCopy < length) {
                int missing = length - toCopy;
                LOGGER.warn("Not enough entropy in the pool. Filling {} bytes with SecureRandom.", missing);
                SecureRandom secureRandom = new SecureRandom();
                byte[] fallback = new byte[missing];
                secureRandom.nextBytes(fallback);
                System.arraycopy(fallback, 0, result, toCopy, missing);
            }

            return result;
        }
    }

    public int sizeBytes() {
        synchronized (poolData) {
            return poolData.size();
        }
    }

    public int maxSizeBytes() {
        return maxPoolSizeBytes;
    }

    public double fillRatio() {
        return (double) sizeBytes() / (double) maxPoolSizeBytes;
    }

    public boolean isSatisfied() {
        return false;
    }
}