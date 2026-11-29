package com.othello.replay;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.view.BoardSkinManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Raccoglie le mosse effettuate durante una partita,
// le relative valutazioni e il risultato finale.
public final class ReplayRecorder {

    // Modalità di gioco utilizzata durante la partita.
    private final String mode;

    // Livello di difficoltà selezionato per il Bot.
    private final String difficulty;

    // Tema grafico della scacchiera utilizzato durante la partita.
    private final BoardSkinManager.Skin skin;

    // Lista che contiene tutte le mosse effettuate e le relative valutazioni.
    private final List<ReplayMove> moves = new ArrayList<>();

    // Oggetto che analizza e assegna una valutazione alle mosse effettuate.
    private final MoveAnalyzer analyzer = new MoveAnalyzer();

    // Indica se la partita è già stata salvata,
    // evitando di salvarla più di una volta.
    private boolean saved;

    // Costruttore: inizializza le informazioni relative alla partita.
    public ReplayRecorder(String mode, String difficulty, BoardSkinManager.Skin skin) {
        this.mode = mode;

        // Se la difficoltà è null, assegna una stringa vuota.
        // Altrimenti conserva il livello di difficoltà ricevuto.
        this.difficulty = difficulty == null ? "" : difficulty;

        this.skin = skin;
    }

    // Registra una mossa effettuata durante la partita
    // e ne calcola la valutazione attraverso MoveAnalyzer.
    public void record(Board beforeMove, Move move, int player) {
        moves.add(analyzer.analyze(beforeMove, move, player));
    }

    // Conclude la registrazione della partita e salva
    // tutte le informazioni insieme al risultato finale.
    public void finish(Board finalPosition, String result) throws IOException {

        // Se la partita è già stata salvata, interrompe il metodo.
        if (saved) return;

        // Crea un oggetto ReplayGame contenente:
        // data della partita, modalità, difficoltà, tema grafico,
        // risultato finale, punteggio dei giocatori e lista delle mosse.
        // Successivamente salva la partita attraverso ReplayStore.
        ReplayStore.save(new ReplayGame(ReplayStore.now(), mode, difficulty, skin, result,
                finalPosition.count(Board.BLACK), finalPosition.count(Board.WHITE), moves));

        // Imposta saved a true per indicare che il salvataggio è stato completato.
        saved = true;
    }
}
