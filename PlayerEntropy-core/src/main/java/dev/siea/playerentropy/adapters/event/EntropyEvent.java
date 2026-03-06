package dev.siea.playerentropy.adapters.event;

import dev.siea.playerentropy.source.EntropySource;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * A single entropy event carrying numeric or byte data only.
 * Works for any source (movement, chat, interact, custom).
 */
public class EntropyEvent extends EntropySource {

    private final long timestamp;
    private final byte[] entropyData;

    public EntropyEvent(byte[] entropyData) {
        this.timestamp = System.currentTimeMillis();
        this.entropyData = entropyData != null ? Arrays.copyOf(entropyData, entropyData.length) : new byte[0];
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public byte[] serialize() {
        ByteBuffer buffer = ByteBuffer.allocate(Long.BYTES + entropyData.length);
        buffer.putLong(timestamp);
        buffer.put(entropyData);
        return buffer.array();
    }

    /* ===== Helper factory methods for common primitives ===== */

    public static EntropyEvent fromDoubles(double... values) {
        ByteBuffer buffer = ByteBuffer.allocate(Double.BYTES * values.length);
        for (double v : values) buffer.putDouble(v);
        return new EntropyEvent(buffer.array());
    }

    public static EntropyEvent fromFloats(float... values) {
        ByteBuffer buffer = ByteBuffer.allocate(Float.BYTES * values.length);
        for (float v : values) buffer.putFloat(v);
        return new EntropyEvent(buffer.array());
    }

    public static EntropyEvent fromInts(int... values) {
        ByteBuffer buffer = ByteBuffer.allocate(Integer.BYTES * values.length);
        for (int v : values) buffer.putInt(v);
        return new EntropyEvent(buffer.array());
    }

    public static EntropyEvent fromBytes(byte[] bytes) {
        return new EntropyEvent(bytes);
    }
}