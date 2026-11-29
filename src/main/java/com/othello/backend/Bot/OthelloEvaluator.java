
package com.othello.backend.Bot;

// Si occupa di valutare quanto è vantaggiosa una determinata situazione della scacchiera.
public class OthelloEvaluator {

    // Matrice che assegna un valore a ogni posizione della scacchiera.
    // Le caselle più vantaggiose, come gli angoli, hanno un punteggio maggiore.
    private static final int[][] WEIGHTS = {
            {100, -20, 10,  5,  5, 10, -20, 100},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            { 10,  -2, -1, -1, -1, -1,  -2,  10},
            {  5,  -2, -1, -1, -1, -1,  -2,   5},
            {  5,  -2, -1, -1, -1, -1,  -2,   5},
            { 10,  -2, -1, -1, -1, -1,  -2,  10},
            {-20, -50, -2, -2, -2, -2, -50, -20},
            {100, -20, 10,  5,  5, 10, -20, 100}
    };

    // Valuta la scacchiera dal punto di vista del giocatore indicato.
    public int evaluate(Board board, int me) {

        // Individua il colore dell'avversario.
        int opp = Board.opponent(me);

        // Conta le pedine del giocatore e quelle dell'avversario.
        int myCount = board.count(me);
        int oppCount = board.count(opp);

        // Conta le mosse valide disponibili per entrambi i giocatori.
        int myMoves = board.getValidMoves(me).size();
        int oppMoves = board.getValidMoves(opp).size();

        // Se nessuno dei due giocatori può più muovere,
        // il risultato viene calcolato in base al numero di pedine.
        if (myMoves == 0 && oppMoves == 0) {
            return (myCount - oppCount) * 1000;
        }

        // Calcola il punteggio in base alla posizione delle pedine.
        int positional = 0;

        // Scorre tutte le caselle della scacchiera.
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {

                // Recupera il valore della casella corrente.
                int v = board.get(r, c);

                // Aggiunge il peso della posizione se la casella
                // contiene una pedina del giocatore.
                if (v == me) positional += WEIGHTS[r][c];

                // Sottrae il peso se la casella contiene
                // una pedina dell'avversario.
                else if (v == opp) positional -= WEIGHTS[r][c];
            }
        }

        // Calcola la differenza tra le mosse disponibili
        // per il giocatore e quelle dell'avversario.
        int mobility = myMoves - oppMoves;

        // Nel finale (oltre 54 caselle occupate) i pezzi contano di più.
        // Calcola quante caselle sono occupate complessivamente.
        int filled = myCount + oppCount;

        // Aumenta il peso delle pedine quando la partita è vicina alla fine.
        int pieceWeight = filled > 54 ? 10 : 1;

        // Calcola la differenza tra le pedine dei due giocatori,
        // tenendo conto del peso stabilito.
        int pieces = (myCount - oppCount) * pieceWeight;

        // Restituisce il punteggio complessivo considerando:
        // posizione delle pedine, mosse disponibili e numero di pedine.
        return positional * 10 + mobility * 8 + pieces;
    }
}
