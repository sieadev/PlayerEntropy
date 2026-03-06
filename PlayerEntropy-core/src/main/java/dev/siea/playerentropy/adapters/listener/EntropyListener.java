package dev.siea.playerentropy.adapters.listener;

import dev.siea.playerentropy.adapters.event.EntropyEvent;

public abstract class EntropyListener {
    public abstract void onEvent(EntropyEvent entropyEvent);
}
