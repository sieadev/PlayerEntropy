package dev.siea.playerentropy;

import dev.siea.playerentropy.adapters.listener.EntropyListener;
import dev.siea.playerentropy.pool.EntropyPool;

public abstract class PoolWrapper {
    private final EntropyPool pool;

    public PoolWrapper() {
        pool = new EntropyPool();
    }

    EntropyPool getPool() {
        return pool;
    }

    protected boolean isSatisfied() {
        return pool.isSatisfied();
    }

    protected EntropyListener getListener() {
        return pool;
    }
}
