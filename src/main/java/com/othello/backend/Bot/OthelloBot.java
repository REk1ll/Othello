
package com.othello.backend.Bot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Gestisce il comportamento del Bot e la scelta delle mosse durante la partita.
public class OthelloBot {

    // Valore utilizzato come limite massimo e minimo durante la ricerca delle mosse.
    private static final int INF = Integer.MAX_VALUE / 2;

    // Indica il livello di difficoltà scelto per il Bot.
    private final Difficulty difficulty;

    // Oggetto che valuta quanto è vantaggiosa una determinata situazione della scacchiera.
    private final OthelloEvaluator evaluator = new OthelloEvaluator();

    // Generatore di numeri casuali utilizzato per introdurre eventuali errori nelle scelte.
    private final Random rnd;

    // Costruttore che riceve il livello di difficoltà e crea un generatore casuale.
    public OthelloBot(Difficulty difficulty) {
        this(difficulty, new Random());
    }

    // Il costruttore con Random permette di riprodurre le partite nei test.
    public OthelloBot(Difficulty difficulty, Random rnd) {
        this.difficulty = difficulty;
        this.rnd = rnd;
    }

    // Restituisce il livello di difficoltà del Bot.
    public Difficulty getDifficulty() {
        return difficulty;
    }

     // Sceglie la mossa per il giocatore indicato.
     //Restituisce null se il giocatore non ha mosse legali.
    public Move chooseMove(Board board, int player) {

        // Recupera tutte le mosse valide per il giocatore corrente.
        List<Move> moves = board.getValidMoves(player);

        // Se non ci sono mosse disponibili, restituisce null.
        if (moves.isEmpty()) return null;

        // Se esiste una sola mossa possibile, la restituisce direttamente.
        if (moves.size() == 1) return moves.get(0);

        // 1. Valuta ogni mossa con la ricerca e aggiunge il rumore del livello.
        List<ScoredMove> scored = new ArrayList<>();

        for (Move m : moves) {

            // Crea una copia della scacchiera per simulare la mossa
            // senza modificare quella della partita reale.
            Board next = new Board(board);
            next.applyMove(m, player);

            // Calcola il punteggio della mossa attraverso l'algoritmo di ricerca.
            int score = search(next, Board.opponent(player), player,
                    difficulty.getDepth() - 1, -INF, INF);

            // Aggiunge una componente casuale al punteggio in base alla difficoltà.
            score += noise();

            // Memorizza la mossa insieme al punteggio ottenuto.
            scored.add(new ScoredMove(m, score));
        }

        // 2. Ordina dalla mossa migliore alla peggiore in base al punteggio.
        scored.sort((a, b) -> Integer.compare(b.score, a.score));

        // 3. Controlla se il Bot deve commettere un errore in base
        // alla probabilità stabilita dal livello di difficoltà.
        if (scored.size() > 1 && rnd.nextDouble() < difficulty.getErrorProbability()) {

            // Sbaglio: sceglie casualmente una mossa diversa dalla migliore.
            int idx = 1 + rnd.nextInt(scored.size() - 1);
            return scored.get(idx).move;
        }

        // Se non commette un errore, restituisce la mossa con il punteggio più alto.
        return scored.get(0).move;
    }

    // Algoritmo Minimax con potatura Alpha-Beta.
    // Il punteggio viene sempre calcolato dal punto di vista del Bot.
    private int search(Board board, int current, int me, int depth, int alpha, int beta) {

        // Se è stata raggiunta la profondità massima di ricerca
        // oppure la partita è terminata, valuta la situazione attuale.
        if (depth <= 0 || board.isGameOver()) {
            return evaluator.evaluate(board, me);
        }

        // Recupera le mosse disponibili per il giocatore corrente.
        List<Move> moves = board.getValidMoves(current);

        // Se non ci sono mosse disponibili, il giocatore passa il turno
        // e la ricerca continua con l'avversario.
        if (moves.isEmpty()) {
            return search(board, Board.opponent(current), me, depth - 1, alpha, beta);
        }

        // Controlla se il giocatore corrente è il Bot oppure l'avversario.
        // Il Bot cerca di massimizzare il punteggio, mentre l'avversario
        // cerca di minimizzarlo.
        boolean maximizing = (current == me);

        // Inizializza il miglior punteggio in base al tipo di giocatore.
        int best = maximizing ? -INF : INF;

        // Analizza tutte le mosse disponibili.
        for (Move m : moves) {

            // Crea una copia della scacchiera per simulare la mossa.
            Board next = new Board(board);
            next.applyMove(m, current);

            // Continua la ricerca considerando il turno dell'avversario.
            int val = search(next, Board.opponent(current), me, depth - 1, alpha, beta);

            // Se è il turno del Bot, cerca il punteggio più alto.
            if (maximizing) {
                best = Math.max(best, val);
                alpha = Math.max(alpha, best);
            } else {
                // Se è il turno dell'avversario, cerca il punteggio più basso.
                best = Math.min(best, val);
                beta = Math.min(beta, best);
            }

            // Interrompe la ricerca quando non è più necessario
            // analizzare le altre mosse (potatura Alpha-Beta).
            if (beta <= alpha) break;
        }

        return best;
    }

    // Aggiunge una variazione casuale al punteggio della mossa.
    // Più il livello è basso, maggiore può essere la variazione.
    private int noise() {
        int n = difficulty.getNoise();

        // Se il rumore è zero, restituisce zero senza modificare il punteggio.
        if (n == 0) return 0;

        // Genera un valore casuale compreso tra -n e +n.
        return (int) Math.round((rnd.nextDouble() * 2 - 1) * n);
    }

    // Classe interna che associa ogni mossa al punteggio ottenuto durante la valutazione.
    private static final class ScoredMove {

        // Mossa analizzata.
        final Move move;

        // Punteggio assegnato alla mossa.
        final int score;

        // Costruttore che associa la mossa al relativo punteggio.
        ScoredMove(Move move, int score) {
            this.move = move;
            this.score = score;
        }
    }
}
