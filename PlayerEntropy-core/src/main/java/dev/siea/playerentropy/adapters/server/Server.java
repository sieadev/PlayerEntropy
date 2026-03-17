package dev.siea.playerentropy.adapters.server;

import dev.siea.playerentropy.PoolWrapper;
import dev.siea.playerentropy.source.EntropySourceProfile;
import dev.siea.playerentropy.source.EntropySourceType;

public abstract class Server extends PoolWrapper {
    private final EntropySourceProfile profile;

    protected Server() {
        this(EntropySourceProfile.HIGH_ENTROPY);
    }

    protected Server(EntropySourceProfile profile) {
        super(profile.getMaxPoolSizeBytes());
        this.profile = profile;
    }

    protected final void init() {
        for (EntropySourceType e : profile.getSources()) {
            register(e);
        }
    }

    abstract void register(EntropySourceType entropySourceType);

    abstract void unregister(EntropySourceType entropySourceType);
}