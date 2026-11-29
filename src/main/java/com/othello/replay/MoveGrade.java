
package com.othello.replay;

// Definisce i possibili giudizi che possono essere assegnati a una mossa.
public enum MoveGrade {

    // Ogni valore rappresenta una diversa qualità della mossa.
    INACCURACY("?", "Mossa imprecisa"),
    GOOD("👍", "Buona mossa"),
    BEST("★", "Mossa migliore"),
    BLUNDER("!?", "Errore grave"),
    VERY_GOOD("!", "Mossa molto buona");

    // Simbolo utilizzato per rappresentare graficamente il giudizio.
    private final String symbol;

    // Descrizione testuale del giudizio assegnato.
    private final String description;

    // Costruttore: assegna a ogni giudizio un simbolo e una descrizione.
    MoveGrade(String symbol, String description) {
        this.symbol = symbol;
        this.description = description;
    }

    // Restituisce il simbolo associato al giudizio.
    public String symbol() { return symbol; }

    // Restituisce la descrizione del giudizio.
    public String description() { return description; }

    // Determina la qualità della mossa in base alla perdita di punteggio.
    public static MoveGrade fromLoss(int scoreLoss) {

        // Se non è stato perso punteggio, la mossa è considerata la migliore.
        if (scoreLoss <= 0) return BEST;

        // Se la perdita è molto bassa, la mossa è considerata molto buona.
        if (scoreLoss <= 10) return VERY_GOOD;

        // Se la perdita è contenuta, la mossa è considerata buona.
        if (scoreLoss <= 35) return GOOD;

        // Se la perdita è elevata, la mossa viene considerata imprecisa.
        if (scoreLoss <= 90) return INACCURACY;

        // Se la perdita supera 90 punti, viene considerata un errore grave.
        return BLUNDER;
    }
}
