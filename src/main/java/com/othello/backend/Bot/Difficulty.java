package com.othello.backend.Bot;

public enum Difficulty {

    // profondità di ricerca, rumore massimo sul punteggio, probabilità di sbagliare
    FACILE(1, 150, 0.40, 1000),
    MEDIO(2, 60, 0.20, 700),
    DIFFICILE(3, 20, 0.07, 400),
    ESPERTO(5, 0, 0.0, 180);

    private final int depth;
    private final int noise;
    private final double errorProbability;
    private final int moveDelayMillis;

    Difficulty(int depth, int noise, double errorProbability, int moveDelayMillis) {
        this.depth = depth;
        this.noise = noise;
        this.errorProbability = errorProbability;
        this.moveDelayMillis = moveDelayMillis;
    }

    public int getDepth() { return depth; }
    public int getNoise() { return noise; }
    public double getErrorProbability() { return errorProbability; }
    public int getMoveDelayMillis() { return moveDelayMillis; }

    /** Precisione = probabilità che il bot scelga la mossa migliore */
    public double getPrecision() { return 1.0 - errorProbability; }
}
