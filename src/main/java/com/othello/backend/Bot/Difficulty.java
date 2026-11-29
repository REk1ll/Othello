
package com.othello.backend.Bot;

// Definisce i diversi livelli di difficoltà del Bot.
public enum Difficulty {

    // Ogni livello stabilisce la profondità di ricerca,
    // il rumore massimo sul punteggio, la probabilità di errore
    // e il tempo di attesa prima di effettuare una mossa.

    FACILE(1, 150, 0.40, 1000),
    MEDIO(2, 60, 0.20, 700),
    DIFFICILE(3, 20, 0.07, 400),
    ESPERTO(5, 0, 0.0, 180);

    // Numero di mosse future che il Bot considera durante la ricerca.
    private final int depth;

    // Valore massimo di variazione casuale applicata al punteggio.
    private final int noise;

    // Probabilità che il Bot non scelga la mossa migliore.
    private final double errorProbability;

    // Tempo di attesa del Bot prima di effettuare la mossa, in millisecondi.
    private final int moveDelayMillis;

    // Costruttore: assegna i parametri relativi al livello di difficoltà.
    Difficulty(int depth, int noise, double errorProbability, int moveDelayMillis) {
        this.depth = depth;
        this.noise = noise;
        this.errorProbability = errorProbability;
        this.moveDelayMillis = moveDelayMillis;
    }

    // Restituisce la profondità di ricerca del Bot.
    public int getDepth() { return depth; }

    // Restituisce il rumore massimo applicabile al punteggio.
    public int getNoise() { return noise; }

    // Restituisce la probabilità di errore del Bot.
    public double getErrorProbability() { return errorProbability; }

    // Restituisce il tempo di attesa prima della mossa.
    public int getMoveDelayMillis() { return moveDelayMillis; }

    //Restituisce la precisione del Bot, cioè la probabilità che scelga la mossa migliore. 
    public double getPrecision() {
        return 1.0 - errorProbability;
    }
}
