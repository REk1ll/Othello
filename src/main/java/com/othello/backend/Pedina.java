package com.othello.backend;
public enum Pedina {
    VUOTA, NERA, BIANCA;

    public Pedina opposto() {
        return switch (this) {
            case NERA -> BIANCA;
            case BIANCA -> NERA;
            case VUOTA -> throw new IllegalStateException("Una casella vuota non ha un colore opposto.");
        };
    }
}
