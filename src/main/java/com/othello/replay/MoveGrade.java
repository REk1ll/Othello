package com.othello.replay;

/** Simboli sintetici di valutazione, ispirati alle annotazioni scacchistiche. */
public enum MoveGrade {
    INACCURACY("?", "Mossa imprecisa"),
    GOOD("👍", "Buona mossa"),
    BEST("★", "Mossa migliore"),
    BLUNDER("!?", "Errore grave"),
    VERY_GOOD("!", "Mossa molto buona");

    private final String symbol;
    private final String description;

    MoveGrade(String symbol, String description) {
        this.symbol = symbol;
        this.description = description;
    }

    public String symbol() { return symbol; }
    public String description() { return description; }

    public static MoveGrade fromLoss(int scoreLoss) {
        if (scoreLoss <= 0) return BEST;
        if (scoreLoss <= 10) return VERY_GOOD;
        if (scoreLoss <= 35) return GOOD;
        if (scoreLoss <= 90) return INACCURACY;
        return BLUNDER;
    }
}
