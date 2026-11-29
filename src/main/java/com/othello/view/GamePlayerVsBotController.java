package com.othello.view;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Difficulty;
import com.othello.backend.Bot.Move;
import com.othello.backend.Bot.OthelloBot;
import com.othello.backend.Pedina;
import com.othello.backend.Posizione;
import com.othello.replay.ReplayRecorder;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

/** Partita contro il bot backend: la ricerca gira fuori dal thread grafico. */
public class GamePlayerVsBotController {
    private static final int PLAYER = Board.BLACK;
    private static final int BOT = Board.WHITE;

    @FXML private OthelloBoardView board;
    @FXML private Label blackScore;
    @FXML private Label whiteScore;
    @FXML private Label turnLabel;
    @FXML private Label statusLabel;
    @FXML private Label difficultyLabel;

    private Board game;
    private Difficulty difficulty = Difficulty.FACILE;
    private OthelloBot bot;
    private long gameGeneration;
    private boolean botThinking;
    private Task<Move> currentBotTask;
    private BoardSkinManager.Skin selectedSkin;
    private ReplayRecorder replayRecorder;
    private String cheatCodeBuffer = "";
    private boolean cheatCodeWon;
    private final javafx.event.EventHandler<KeyEvent> cheatCodeHandler = this::handleCheatCode;

    @FXML
    private void initialize() {
        selectedSkin = BoardSkinManager.getSelected();
        board.setSkin(selectedSkin);
        board.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (oldScene != null) oldScene.removeEventFilter(KeyEvent.KEY_TYPED, cheatCodeHandler);
            if (newScene != null) newScene.addEventFilter(KeyEvent.KEY_TYPED, cheatCodeHandler);
        });
        aggiornaEtichettaDifficolta();
        nuovaPartita();
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        if (difficultyLabel != null) aggiornaEtichettaDifficolta();
        if (game != null) nuovaPartita();
    }

    @FXML private void onRestart() { nuovaPartita(); }

    @FXML
    private void onMenu() {
        gameGeneration++;
        if (currentBotTask != null) currentBotTask.cancel(true);
        try {
            Parent menu = FXMLLoader.load(getClass().getResource("MainMenu.fxml"));
            Stage stage = (Stage) board.getScene().getWindow();
            SceneNavigator.show(stage, menu, "Othello");
        } catch (IOException | NullPointerException e) {
            statusLabel.setText("Impossibile tornare al menu: " + e.getMessage());
        }
    }

    private void aggiornaEtichettaDifficolta() {
        difficultyLabel.setText("PLAYER VS BOT · " + difficulty.name());
    }

    private void nuovaPartita() {
        if (currentBotTask != null) currentBotTask.cancel(true);
        currentBotTask = null;
        gameGeneration++;
        botThinking = false;
        cheatCodeBuffer = "";
        cheatCodeWon = false;
        game = new Board();
        bot = new OthelloBot(difficulty);
        replayRecorder = new ReplayRecorder("Player vs Bot", difficulty.name(), selectedSkin);
        statusLabel.setText("Gioca con il Nero. Scegli una casella evidenziata.");
        aggiornaTabellone();
    }

    private void gioca(int row, int col) {
        if (botThinking || game.isGameOver() || cheatCodeWon) return;
        boolean valid = game.getValidMoves(PLAYER).stream()
                .anyMatch(move -> move.getRow() == row && move.getCol() == col);
        if (!valid) return;

        Move playerMove = new Move(row, col);
        replayRecorder.record(new Board(game), playerMove, PLAYER);
        game.applyMove(playerMove, PLAYER);
        AudioManager.playCue(selectedSkin, AudioManager.Cue.MOVE);
        aggiornaTabellone();
        if (game.isGameOver()) {
            mostraEsito();
            return;
        }
        avviaTurnoBot(false);
    }

    private void handleCheatCode(KeyEvent event) {
        if (game == null || game.isGameOver() || cheatCodeWon || botThinking) return;
        String typed = event.getCharacter().toLowerCase(java.util.Locale.ROOT);
        if (typed.length() != 1 || typed.charAt(0) < 'a' || typed.charAt(0) > 'z') {
            cheatCodeBuffer = "";
            return;
        }
        cheatCodeBuffer = (cheatCodeBuffer + typed).substring(Math.max(0, cheatCodeBuffer.length() - 2));
        if (cheatCodeBuffer.equals("win")) {
            cheatCodeWon = true;
            mostraEsito();
        }
    }

    private void avviaTurnoBot(boolean giocatoreSaltaTurno) {
        List<Move> mosseBot = game.getValidMoves(BOT);
        if (mosseBot.isEmpty()) {
            statusLabel.setText("Il bot passa. Tocca di nuovo a te.");
            aggiornaTabellone();
            return;
        }

        botThinking = true;
        turnLabel.setText("Turno: Bot");
        statusLabel.setText(giocatoreSaltaTurno
                ? "Non hai mosse legali: turno saltato. Il bot sta pensando…"
                : "Il bot sta pensando…");
        long generation = gameGeneration;
        Board snapshot = new Board(copiaStato());
        OthelloBot botForTurn = bot;
        Difficulty difficultyForTurn = difficulty;

        Task<Move> task = new Task<>() {
            @Override
            protected Move call() throws InterruptedException {
                long started = System.nanoTime();
                Move chosen = botForTurn.chooseMove(snapshot, BOT);
                long elapsedMillis = (System.nanoTime() - started) / 1_000_000;
                long remainingMillis = difficultyForTurn.getMoveDelayMillis() - elapsedMillis;
                if (remainingMillis > 0) Thread.sleep(remainingMillis);
                return chosen;
            }
        };
        currentBotTask = task;
        task.setOnSucceeded(event -> {
            // Un risultato può arrivare dopo che il turno è stato annullato o
            // sostituito. Applica una sola risposta, solo se è ancora il task attivo.
            if (generation != gameGeneration || currentBotTask != task || !botThinking) return;
            currentBotTask = null;
            botThinking = false;
            Move move = task.getValue();
            if (move != null && game.getValidMoves(BOT).stream().anyMatch(legal ->
                    legal.getRow() == move.getRow() && legal.getCol() == move.getCol())) {
                replayRecorder.record(new Board(game), move, BOT);
                game.applyMove(move, BOT);
                AudioManager.playCue(selectedSkin, AudioManager.Cue.MOVE);
            } else if (move == null) {
                statusLabel.setText("Il bot non ha trovato una mossa valida.");
                aggiornaTabellone();
                return;
            }
            aggiornaTabellone();
            if (game.isGameOver()) {
                mostraEsito();
            } else if (game.getValidMoves(PLAYER).isEmpty()) {
                if (game.getValidMoves(BOT).isEmpty()) mostraEsito();
                else avviaTurnoBot(true);
            } else {
                statusLabel.setText("Tocca a te.");
            }
        });
        task.setOnFailed(event -> {
            if (generation != gameGeneration) return;
            currentBotTask = null;
            botThinking = false;
            statusLabel.setText("Errore durante la mossa del bot: " + task.getException().getMessage());
            aggiornaTabellone();
        });
        Thread worker = new Thread(task, "othello-bot-turn");
        worker.setDaemon(true);
        worker.start();
    }

    private int[][] copiaStato() {
        int[][] copy = new int[Board.SIZE][Board.SIZE];
        for (int row = 0; row < Board.SIZE; row++)
            for (int col = 0; col < Board.SIZE; col++)
                copy[row][col] = game.get(row, col);
        return copy;
    }

    private void aggiornaTabellone() {
        Set<Posizione> legal = botThinking ? Set.of() : game.getValidMoves(PLAYER).stream()
                .map(move -> new Posizione(move.getRow(), move.getCol()))
                .collect(Collectors.toSet());
        board.render(convertiStato(), legal, position -> gioca(position.riga(), position.colonna()));
        blackScore.setText(Integer.toString(game.count(PLAYER)));
        whiteScore.setText(Integer.toString(game.count(BOT)));
        turnLabel.setText(botThinking ? "Turno: Bot" : "Turno: Tu");
    }

    private Pedina[][] convertiStato() {
        Pedina[][] result = new Pedina[Board.SIZE][Board.SIZE];
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                result[row][col] = switch (game.get(row, col)) {
                    case Board.BLACK -> Pedina.NERA;
                    case Board.WHITE -> Pedina.BIANCA;
                    default -> Pedina.VUOTA;
                };
            }
        }
        return result;
    }

    private void mostraEsito() {
        if (cheatCodeWon) {
            BoardSkinManager.recordVictory(difficulty);
            String reward = difficulty == Difficulty.MEDIO ? " Skin Eva01 sbloccata!"
                    : difficulty == Difficulty.DIFFICILE ? " Skin Heaven & Hell sbloccata!" : "";
            statusLabel.setText("Hai vinto!" + reward + " (cheat code)");
            turnLabel.setText("Fine partita");
            board.render(convertiStato(), Set.of(), ignored -> { });
            AudioManager.playCue(selectedSkin, AudioManager.Cue.VICTORY);
            salvaReplay("Vittoria giocatore (cheat code)");
            return;
        }
        int playerScore = game.count(PLAYER);
        int botScore = game.count(BOT);
        if (playerScore > botScore) {
            BoardSkinManager.recordVictory(difficulty);
            String reward = difficulty == Difficulty.MEDIO ? " Skin Eva01 sbloccata!"
                    : difficulty == Difficulty.DIFFICILE ? " Skin Heaven & Hell sbloccata!" : "";
            statusLabel.setText("Hai vinto!" + reward);
            AudioManager.playCue(selectedSkin, AudioManager.Cue.VICTORY);
            salvaReplay("Vittoria giocatore");
        } else if (playerScore == botScore) {
            statusLabel.setText("Pareggio.");
            AudioManager.playCue(selectedSkin, AudioManager.Cue.DRAW);
            salvaReplay("Pareggio");
        } else {
            statusLabel.setText("Ha vinto il bot.");
            AudioManager.playCue(selectedSkin, AudioManager.Cue.DEFEAT);
            salvaReplay("Vittoria bot");
        }
        turnLabel.setText("Fine partita");
        board.render(convertiStato(), Set.of(), ignored -> { });
    }

    private void salvaReplay(String result) {
        try {
            replayRecorder.finish(game, result);
        } catch (IOException e) {
            statusLabel.setText(statusLabel.getText() + " · Replay non salvato: " + e.getMessage());
        }
    }
}
