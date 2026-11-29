package com.othello.backend.Bot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OthelloBot {

    private static final int INF = Integer.MAX_VALUE / 2;

    private final Difficulty difficulty;
    private final OthelloEvaluator evaluator = new OthelloEvaluator();
    private final Random rnd;

    public OthelloBot(Difficulty difficulty) {
        this(difficulty, new Random());
    }

    /** Il costruttore con Random permette di riprodurre le partite nei test */
    public OthelloBot(Difficulty difficulty, Random rnd) {
        this.difficulty = difficulty;
        this.rnd = rnd;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Sceglie la mossa per il giocatore {@code player}.
     * Restituisce null se il giocatore non ha mosse legali (passa il turno).
     */
    public Move chooseMove(Board board, int player) {
        List<Move> moves = board.getValidMoves(player);
        if (moves.isEmpty()) return null;
        if (moves.size() == 1) return moves.get(0);

        // 1. Valuta ogni mossa con la ricerca e aggiunge il rumore del livello
        List<ScoredMove> scored = new ArrayList<>();
        for (Move m : moves) {
            Board next = new Board(board);
            next.applyMove(m, player);

            int score = search(next, Board.opponent(player), player,
                    difficulty.getDepth() - 1, -INF, INF);

            score += noise();
            scored.add(new ScoredMove(m, score));
        }

        // 2. Ordina dalla mossa migliore alla peggiore
        scored.sort((a, b) -> Integer.compare(b.score, a.score));

        // 3. Decisione di precisione: rand contro la probabilità di errore
        if (scored.size() > 1 && rnd.nextDouble() < difficulty.getErrorProbability()) {
            // Sbaglio: scelgo una mossa diversa dalla migliore
            int idx = 1 + rnd.nextInt(scored.size() - 1);
            return scored.get(idx).move;
        }

        return scored.get(0).move;
    }

    /** Minimax con potatura Alpha-Beta. Il punteggio è sempre visto dal punto di vista di {@code me}. */
    private int search(Board board, int current, int me, int depth, int alpha, int beta) {
        if (depth <= 0 || board.isGameOver()) {
            return evaluator.evaluate(board, me);
        }

        List<Move> moves = board.getValidMoves(current);
        if (moves.isEmpty()) {
            // Il giocatore corrente passa il turno
            return search(board, Board.opponent(current), me, depth - 1, alpha, beta);
        }

        boolean maximizing = (current == me);
        int best = maximizing ? -INF : INF;

        for (Move m : moves) {
            Board next = new Board(board);
            next.applyMove(m, current);

            int val = search(next, Board.opponent(current), me, depth - 1, alpha, beta);

            if (maximizing) {
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
            } else {
                best = Math.min(best, val);
                beta = Math.min(beta, best);
            }

            if (beta <= alpha) break; // potatura
        }
        return best;
    }

    /** Rumore uniforme in [-noise, +noise]: più il livello è basso, più il punteggio viene disturbato */
    private int noise() {
        int n = difficulty.getNoise();
        if (n == 0) return 0;
        return (int) Math.round((rnd.nextDouble() * 2 - 1) * n);
    }

    private static final class ScoredMove {
        final Move move;
        final int score;

        ScoredMove(Move move, int score) {
            this.move = move;
            this.score = score;
        }
    }
}
