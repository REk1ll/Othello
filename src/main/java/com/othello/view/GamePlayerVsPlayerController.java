package com.othello.view;

import com.othello.backend.Othello;
import com.othello.backend.Pedina;
import com.othello.backend.Posizione;
import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.replay.ReplayRecorder;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/** Gestisce una partita locale a due giocatori sullo stesso dispositivo. */
public class GamePlayerVsPlayerController {
    @FXML private OthelloBoardView board;
    @FXML private Label blackScore;
    @FXML private Label whiteScore;
    @FXML private Label turnLabel;
    @FXML private Label statusLabel;

    private Othello game;
    private ReplayRecorder replayRecorder;
    private BoardSkinManager.Skin selectedSkin;

    @FXML
    private void initialize() {
        selectedSkin = BoardSkinManager.getSelected();
        board.setSkin(selectedSkin);
        nuovaPartita();
    }

    @FXML private void onRestart() { nuovaPartita(); }

    @FXML
    private void onMenu() {
        try {
            Parent menu = FXMLLoader.load(getClass().getResource("MainMenu.fxml"));
            Stage stage = (Stage) board.getScene().getWindow();
            SceneNavigator.show(stage, menu, "Othello");
        } catch (IOException | NullPointerException e) {
            statusLabel.setText("Impossibile tornare al menu: " + e.getMessage());
        }
    }

    private void nuovaPartita() {
        game = new Othello();
        replayRecorder = new ReplayRecorder("Player vs Player locale", "", selectedSkin);
        statusLabel.setText("Scegli una casella evidenziata per giocare.");
        aggiornaTabellone();
    }

    private void gioca(Posizione posizione) {
        Pedina giocatorePrecedente = game.getGiocatoreCorrente();
        Board positionBeforeMove = toBotBoard(game.getGriglia());
        Move move = new Move(posizione.riga(), posizione.colonna());
        if (game.isTerminata() || !game.esegui(posizione)) return;
        replayRecorder.record(positionBeforeMove, move,
                giocatorePrecedente == Pedina.NERA ? Board.BLACK : Board.WHITE);
        AudioManager.playCue(selectedSkin, AudioManager.Cue.MOVE);

        aggiornaTabellone();
        if (game.isTerminata()) {
            int nere = game.conta(Pedina.NERA);
            int bianche = game.conta(Pedina.BIANCA);
            String risultato = nere == bianche ? "Pareggio!"
                    : (nere > bianche ? "Vince Player 1 (Nero)!" : "Vince Player 2 (Bianco)!");
            statusLabel.setText("Partita terminata · " + risultato);
            AudioManager.playCue(selectedSkin, nere == bianche
                    ? AudioManager.Cue.DRAW : AudioManager.Cue.VICTORY);
            salvaReplay(nere == bianche ? "Pareggio" : (nere > bianche ? "Nero" : "Bianco"));
        } else if (game.getGiocatoreCorrente() == giocatorePrecedente) {
            statusLabel.setText("L'avversario non ha mosse: tocca di nuovo a " + nomeTurno() + ".");
        } else {
            statusLabel.setText("Tocca a " + nomeTurno() + ".");
        }
    }

    private void aggiornaTabellone() {
        Set<Posizione> mosseValide = game.getMosseValide().stream()
                .map(mossa -> mossa.posizione())
                .collect(Collectors.toSet());
        board.render(game.getGriglia(), mosseValide, this::gioca);
        blackScore.setText(Integer.toString(game.conta(Pedina.NERA)));
        whiteScore.setText(Integer.toString(game.conta(Pedina.BIANCA)));
        turnLabel.setText(game.isTerminata() ? "Fine partita" : "Turno: " + nomeTurno());
    }

    private String nomeTurno() {
        return game.getGiocatoreCorrente() == Pedina.NERA ? "Player 1 · Nero" : "Player 2 · Bianco";
    }

    private void salvaReplay(String result) {
        try {
            replayRecorder.finish(toBotBoard(game.getGriglia()), result);
        } catch (IOException e) {
            statusLabel.setText(statusLabel.getText() + " · Replay non salvato: " + e.getMessage());
        }
    }

    private static Board toBotBoard(Pedina[][] cells) {
        int[][] copy = new int[Othello.DIMENSIONE][Othello.DIMENSIONE];
        for (int row = 0; row < Othello.DIMENSIONE; row++) {
            for (int column = 0; column < Othello.DIMENSIONE; column++) {
                copy[row][column] = switch (cells[row][column]) {
                    case NERA -> Board.BLACK;
                    case BIANCA -> Board.WHITE;
                    case VUOTA -> Board.EMPTY;
                };
            }
        }
        return new Board(copy);
    }
}
