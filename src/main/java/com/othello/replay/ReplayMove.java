package com.othello.replay;

public record ReplayMove(int row, int column, int player, MoveGrade grade, int scoreLoss) {
    public ReplayMove {
        if (row < 0 || row >= 8 || column < 0 || column >= 8) {
            throw new IllegalArgumentException("Coordinate della mossa fuori scacchiera.");
        }
        if (player != 1 && player != 2) {
            throw new IllegalArgumentException("Colore della mossa non valido.");
        }
        if (grade == null || scoreLoss < 0) {
            throw new IllegalArgumentException("Valutazione della mossa non valida.");
        }
    }
}
