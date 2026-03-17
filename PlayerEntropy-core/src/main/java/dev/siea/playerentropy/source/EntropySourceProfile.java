package dev.siea.playerentropy.source;

import java.util.EnumSet;
import java.util.Set;

public class EntropySourceProfile {

    private final Set<EntropySourceType> sources;
    private final int maxPoolSizeBytes;

    private EntropySourceProfile(Set<EntropySourceType> sources, int maxPoolSizeBytes) {
        this.sources = sources;
        this.maxPoolSizeBytes = maxPoolSizeBytes;
    }

    public Set<EntropySourceType> getSources() {
        return sources;
    }

    public int getMaxPoolSizeBytes() {
        return maxPoolSizeBytes;
    }

    public static final EntropySourceProfile HIGH_ENTROPY =
            new EntropySourceProfile(EnumSet.allOf(EntropySourceType.class), 4096);

    public static final EntropySourceProfile LOW_USAGE =
            new EntropySourceProfile(EnumSet.of(
                    EntropySourceType.INTERACT,
                    EntropySourceType.CHAT,
                    EntropySourceType.BLOCK_PLACE,
                    EntropySourceType.BLOCK_BREAK
            ), 1024);

    public static Builder custom() {
        return new Builder();
    }

    public static class Builder {

        private final EnumSet<EntropySourceType> sources =
                EnumSet.noneOf(EntropySourceType.class);
        private int maxPoolSizeBytes = 4096;

        public Builder maxPoolSizeBytes(int maxPoolSizeBytes) {
            if (maxPoolSizeBytes < 32) throw new IllegalArgumentException("maxPoolSizeBytes must be >= 32");
            this.maxPoolSizeBytes = maxPoolSizeBytes;
            return this;
        }

        public Builder enable(EntropySourceType type) {
            sources.add(type);
            return this;
        }

        public Builder disable(EntropySourceType type) {
            sources.remove(type);
            return this;
        }

        public Builder enableAll() {
            sources.addAll(EnumSet.allOf(EntropySourceType.class));
            return this;
        }

        public Builder disableAll() {
            sources.addAll(EnumSet.noneOf(EntropySourceType.class));
            return this;
        }

        public EntropySourceProfile build() {
            return new EntropySourceProfile(sources, maxPoolSizeBytes);
        }
    }
}
