package com.othello.replay;

import com.othello.view.BoardSkinManager;
import java.util.List;

// Rappresenta una partita salvata, contenendo tutte le informazioni
// necessarie per poterla visualizzare successivamente.
public record ReplayGame(long playedAt, String mode, String difficulty,
                        BoardSkinManager.Skin skin, String result,
                        int blackScore, int whiteScore, List<ReplayMove> moves) {

    // Costruttore compatto del record.
    public ReplayGame {

        // Crea una copia non modificabile della lista delle mosse,
        // evitando che venga modificata dopo il salvataggio della partita.
        moves = List.copyOf(moves);
    }

    // Crea una breve descrizione della partita da mostrare nell'elenco
    // delle partite salvate.
    public String summary() {

        // Se è presente un livello di difficoltà, lo aggiunge alla descrizione.
        // Altrimenti lascia vuoto questo elemento.
        String level = difficulty.isBlank() ? "" : " · " + difficulty;

        // Restituisce un riepilogo contenente modalità, difficoltà,
        // risultato finale e punteggio dei due giocatori.
        return mode + level + " · " + result + " · " + blackScore + "–" + whiteScore;
    }
}
