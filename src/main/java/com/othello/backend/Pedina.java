
package com.othello.backend;

// Definisce i possibili stati di una casella della scacchiera.
public enum Pedina {
    VUOTA, NERA, BIANCA;

    // Restituisce il colore della pedina avversaria.
    public Pedina opposto() {
        return switch (this) {
            case NERA -> BIANCA;
            case BIANCA -> NERA;

            // Una casella vuota non può avere un colore opposto.
            case VUOTA -> throw new IllegalStateException("Una casella vuota non ha un colore opposto.");
        }
    }
}
