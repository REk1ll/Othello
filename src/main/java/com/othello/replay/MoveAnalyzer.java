package com.othello.replay;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.backend.Bot.OthelloEvaluator;

// Analizza una mossa confrontandola con alternative che includono la risposta avversaria.
public final class MoveAnalyzer {

    // Oggetto utilizzato per calcolare il punteggio delle diverse situazioni della scacchiera.
    private final OthelloEvaluator evaluator = new OthelloEvaluator();

    // Analizza la mossa effettuata e restituisce una valutazione del suo risultato.
    public ReplayMove analyze(Board position, Move played, int player) {

        // Confronta ogni scelta considerando anche la migliore risposta dell'avversario.
        int bestScore = Integer.MIN_VALUE;

        // Controlla tutte le mosse valide disponibili per il giocatore.
        for (Move candidate : position.getValidMoves(player)) {

            // Crea una copia della scacchiera per simulare la mossa.
            Board next = new Board(position);
            next.applyMove(candidate, player);

            int score = scoreAfterReply(next, player);
            bestScore = Math.max(bestScore, score);
        }

        // Crea una copia della scacchiera per analizzare la mossa realmente effettuata.
        Board afterPlayedMove = new Board(position);
        afterPlayedMove.applyMove(played, player);

        // Usa la stessa ricerca per confrontare correttamente la mossa giocata.
        int playedScore = scoreAfterReply(afterPlayedMove, player);

        // Calcola la differenza tra il miglior punteggio possibile
        // e quello ottenuto con la mossa effettuata.
        // Se la differenza è negativa, il valore viene impostato a zero.
        int loss = Math.max(0, bestScore - playedScore);

        // Restituisce il risultato dell'analisi con le coordinate della mossa,
        // il giocatore, il giudizio assegnato e la perdita di punteggio.
        return new ReplayMove(played.getRow(), played.getCol(), player,
                MoveGrade.fromLoss(loss), loss);
    }

    // Punteggio prudente: presume che l'avversario scelga la risposta migliore.
    private int scoreAfterReply(Board afterMove, int player) {
        if (afterMove.isGameOver()) return evaluator.evaluate(afterMove, player);

        int opponent = Board.opponent(player);
        var replies = afterMove.getValidMoves(opponent);
        if (replies.isEmpty()) {
            // L'avversario passa; se possibile, considera anche la mossa successiva del giocatore.
            var continuations = afterMove.getValidMoves(player);
            if (continuations.isEmpty()) return evaluator.evaluate(afterMove, player);
            int best = Integer.MIN_VALUE;
            for (Move continuation : continuations) {
                Board next = new Board(afterMove);
                next.applyMove(continuation, player);
                best = Math.max(best, evaluator.evaluate(next, player));
            }
            return best;
        }

        int worstForPlayer = Integer.MAX_VALUE;
        for (Move reply : replies) {
            Board next = new Board(afterMove);
            next.applyMove(reply, opponent);
            worstForPlayer = Math.min(worstForPlayer, evaluator.evaluate(next, player));
        }
        return worstForPlayer;
    }
}
