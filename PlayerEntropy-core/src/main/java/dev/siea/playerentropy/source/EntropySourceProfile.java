package dev.siea.playerentropy.source;

import java.util.EnumSet;
import java.util.Set;

public class EntropySourceProfile {

    private final Set<EntropySourceType> sources;

    private EntropySourceProfile(Set<EntropySourceType> sources) {
        this.sources = sources;
    }

    public Set<EntropySourceType> getSources() {
        return sources;
    }

    public static final EntropySourceProfile HIGH_ENTROPY =
            new EntropySourceProfile(EnumSet.allOf(EntropySourceType.class));

    public static final EntropySourceProfile LOW_USAGE =
            new EntropySourceProfile(EnumSet.of(
                    EntropySourceType.INTERACT,
                    EntropySourceType.CHAT,
                    EntropySourceType.BLOCK_PLACE,
                    EntropySourceType.BLOCK_BREAK
            ));

    public static Builder custom() {
        return new Builder();
    }

    public static class Builder {

        private final EnumSet<EntropySourceType> sources =
                EnumSet.noneOf(EntropySourceType.class);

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
            return new EntropySourceProfile(sources);
        }
    }
}
