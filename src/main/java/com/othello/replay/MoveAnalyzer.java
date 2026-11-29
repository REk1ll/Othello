package com.othello.replay;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.backend.Bot.OthelloEvaluator;

// Analizza una mossa confrontandola con la migliore alternativa legale disponibile.
public final class MoveAnalyzer {

    // Oggetto utilizzato per calcolare il punteggio delle diverse situazioni della scacchiera.
    private final OthelloEvaluator evaluator = new OthelloEvaluator();

    // Analizza la mossa effettuata e restituisce una valutazione del suo risultato.
    public ReplayMove analyze(Board position, Move played, int player) {

        // Inizializza il miglior punteggio con il valore minimo possibile.
        int bestScore = Integer.MIN_VALUE;

        // Controlla tutte le mosse valide disponibili per il giocatore.
        for (Move candidate : position.getValidMoves(player)) {

            // Crea una copia della scacchiera per simulare la mossa.
            Board next = new Board(position);
            next.applyMove(candidate, player);

            // Valuta la situazione ottenuta e memorizza il punteggio migliore.
            bestScore = Math.max(bestScore, evaluator.evaluate(next, player));
        }

        // Crea una copia della scacchiera per analizzare la mossa realmente effettuata.
        Board afterPlayedMove = new Board(position);
        afterPlayedMove.applyMove(played, player);

        // Calcola il punteggio ottenuto dopo aver effettuato la mossa scelta.
        int playedScore = evaluator.evaluate(afterPlayedMove, player);

        // Calcola la differenza tra il miglior punteggio possibile
        // e quello ottenuto con la mossa effettuata.
        // Se la differenza è negativa, il valore viene impostato a zero.
        int loss = Math.max(0, bestScore - playedScore);

        // Restituisce il risultato dell'analisi con le coordinate della mossa,
        // il giocatore, il giudizio assegnato e la perdita di punteggio.
        return new ReplayMove(played.getRow(), played.getCol(), player,
                MoveGrade.fromLoss(loss), loss);
    }
}
