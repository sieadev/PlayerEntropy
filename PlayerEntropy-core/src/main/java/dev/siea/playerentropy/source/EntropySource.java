package dev.siea.playerentropy.source;

public abstract class EntropySource {

    public abstract byte[] serialize();

    public abstract long getTimestamp();
}
