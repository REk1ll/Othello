
package com.othello.backend.Bot;

// Rappresenta una mossa attraverso le coordinate di una casella della scacchiera.
public final class Move {

    // Indica la riga e la colonna in cui viene effettuata la mossa.
    private final int row;
    private final int col;

    // Costruttore: assegna alla mossa le coordinate ricevute.
    public Move(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // Restituisce il numero della riga.
    public int getRow() { return row; }

    // Restituisce il numero della colonna.
    public int getCol() { return col; }

    // Restituisce le coordinate della mossa sotto forma di stringa.
    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
