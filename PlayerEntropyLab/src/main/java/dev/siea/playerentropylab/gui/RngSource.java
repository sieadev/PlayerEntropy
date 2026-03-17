package dev.siea.playerentropylab.gui;

public interface RngSource {
    double nextDouble();

    int nextInt(int bound);

    long nextLong();

    void nextBytes(byte[] out);
}
