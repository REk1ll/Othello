package com.othello.view;

import com.othello.backend.Bot.Board;
import com.othello.backend.Bot.Move;
import com.othello.backend.Pedina;
import com.othello.backend.Posizione;
import com.othello.replay.ReplayGame;
import com.othello.replay.MoveGrade;
import com.othello.replay.ReplayMove;
import com.othello.replay.ReplayStore;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/** Elenco e riproduzione passo-passo delle partite concluse. */
public class ReplaysController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    @FXML private ListView<ReplayGame> replayList;
    @FXML private OthelloBoardView board;
    @FXML private Label emptyLabel;
    @FXML private Label gameInfo;
    @FXML private Label blackScore;
    @FXML private Label whiteScore;
    @FXML private Label moveInfo;
    @FXML private Label moveCounter;
    @FXML private ImageView gradeIcon;
    @FXML private Label gradeSymbol;
    @FXML private Button previousButton;
    @FXML private Button nextButton;

    private ReplayGame selected;
    /** Numero di mosse applicate; zero mostra la posizione iniziale. */
    private int moveIndex;

    @FXML
    private void initialize() {
        board.setSkin(BoardSkinManager.getSelected());
        replayList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        replayList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(ReplayGame item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null
                        : DATE_FORMAT.format(Instant.ofEpochMilli(item.playedAt())) + "\n" + item.summary());
                setWrapText(true);
            }
        });
        replayList.getSelectionModel().selectedItemProperty().addListener((observable, oldGame, newGame) -> {
            selected = newGame;
            moveIndex = 0;
            mostraPosizione();
        });

        try {
            List<ReplayGame> games = ReplayStore.loadAll();
            replayList.setItems(FXCollections.observableArrayList(games));
            emptyLabel.setVisible(games.isEmpty());
            emptyLabel.setManaged(games.isEmpty());
            if (!games.isEmpty()) replayList.getSelectionModel().selectFirst();
        } catch (IOException e) {
            emptyLabel.setText("Impossibile leggere i replay: " + e.getMessage());
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
        }
        mostraPosizione();
    }

    @FXML private void onPrevious() {
        if (selected != null && moveIndex > 0) {
            moveIndex--;
            mostraPosizione();
        }
    }

    @FXML private void onNext() {
        if (selected != null && moveIndex < selected.moves().size()) {
            moveIndex++;
            mostraPosizione();
        }
    }

    @FXML
    private void onMenu() {
        try {
            Parent menu = FXMLLoader.load(getClass().getResource("MainMenu.fxml"));
            Stage stage = (Stage) replayList.getScene().getWindow();
            SceneNavigator.show(stage, menu, "Othello");
        } catch (IOException | NullPointerException e) {
            emptyLabel.setText("Impossibile tornare al menu: " + e.getMessage());
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
        }
    }

    private void mostraPosizione() {
        previousButton.setDisable(selected == null || moveIndex == 0);
        nextButton.setDisable(selected == null || moveIndex >= selected.moves().size());
        if (selected == null) {
            gameInfo.setText("Seleziona una partita per rivederla.");
            blackScore.setText("Nero 0");
            whiteScore.setText("Bianco 0");
            moveInfo.setText("");
            gradeIcon.setVisible(false);
            gradeIcon.setManaged(false);
            gradeSymbol.setText("");
            moveCounter.setText("0 / 0");
            board.render(toPedine(new Board()), Set.of(), ignored -> { });
            return;
        }

        board.setSkin(selected.skin());
        Board position = new Board();
        for (int i = 0; i < moveIndex; i++) {
            ReplayMove move = selected.moves().get(i);
            position.applyMove(new Move(move.row(), move.column()), move.player());
        }

        board.render(toPedine(position), Set.of(), ignored -> { });
        blackScore.setText("Nero " + position.count(Board.BLACK));
        whiteScore.setText("Bianco " + position.count(Board.WHITE));
        gameInfo.setText(DATE_FORMAT.format(Instant.ofEpochMilli(selected.playedAt()))
                + " · " + selected.summary());
        moveCounter.setText(moveIndex + " / " + selected.moves().size());

        if (moveIndex == 0) {
            moveInfo.setText("Posizione iniziale");
            gradeIcon.setVisible(false);
            gradeIcon.setManaged(false);
            gradeSymbol.setText("");
        } else {
            ReplayMove move = selected.moves().get(moveIndex - 1);
            String player = move.player() == Board.BLACK ? "Nero" : "Bianco";
            String coordinate = (char) ('A' + move.column()) + Integer.toString(move.row() + 1);
            moveInfo.setText(move.grade().description() + " · " + player + " " + coordinate
                    + " · scarto " + move.scoreLoss());
            String iconFile = switch (move.grade()) {
                case BEST -> "Best_move_icon.png";
                case BLUNDER -> "Blunder_icon.png";
                case VERY_GOOD -> "Great_move_icon.png";
                case INACCURACY -> "Mistake_icon.png";
                case GOOD -> null;
            };
            if (iconFile == null) {
                gradeIcon.setVisible(false);
                gradeIcon.setManaged(false);
                gradeSymbol.setText(move.grade().symbol());
            } else {
                String url = getClass().getResource("/com/othello/view/images/" + iconFile).toExternalForm();
                gradeIcon.setImage(new Image(url, true));
                gradeIcon.setVisible(true);
                gradeIcon.setManaged(true);
                gradeSymbol.setText(move.grade().symbol().equals("!?") ? "!?" : "");
            }
        }
    }

    private static Pedina[][] toPedine(Board board) {
        Pedina[][] cells = new Pedina[Board.SIZE][Board.SIZE];
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                cells[row][col] = switch (board.get(row, col)) {
                    case Board.BLACK -> Pedina.NERA;
                    case Board.WHITE -> Pedina.BIANCA;
                    default -> Pedina.VUOTA;
                };
            }
        }
        return cells;
    }
}
