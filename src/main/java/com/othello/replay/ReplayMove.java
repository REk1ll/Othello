
package com.othello.replay;

// Rappresenta una singola mossa effettuata durante una partita,
// conservando le coordinate, il giocatore e la valutazione ottenuta.
public record ReplayMove(int row, int column, int player, MoveGrade grade, int scoreLoss) {

    // Costruttore compatto del record, utilizzato per controllare
    // che i dati della mossa siano corretti prima di crearla.
    public ReplayMove {

        // Controlla che le coordinate della mossa siano comprese
        // all'interno della scacchiera 8x8.
        if (row < 0 || row >= 8 || column < 0 || column >= 8) {
            throw new IllegalArgumentException("Coordinate della mossa fuori scacchiera.");
        }

        // Controlla che il giocatore sia valido:
        // 1 rappresenta il Nero, mentre 2 rappresenta il Bianco.
        if (player != 1 && player != 2) {
            throw new IllegalArgumentException("Colore della mossa non valido.");
        }

        // Controlla che la valutazione non sia null
        // e che la perdita di punteggio non sia negativa.
        if (grade == null || scoreLoss < 0) {
            throw new IllegalArgumentException("Valutazione della mossa non valida.");
        }
    }
}
