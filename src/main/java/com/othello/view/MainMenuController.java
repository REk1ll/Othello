package com.othello.view;
import java.io.IOException;
import com.othello.backend.Bot.Difficulty;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;


public class MainMenuController {
    @FXML private StackPane rootStack;
    @FXML private BorderPane root;
    @FXML private ImageView logo;
    @FXML private VBox menuBox;
    @FXML private StackPane settingsOverlay;

    @FXML
    private void initialize() {
        Font.loadFont(
                getClass().getResourceAsStream("fonts/FreeSerifBold.ttf"),
                12
        );

        if (logo != null) logo.fitWidthProperty().bind(root.widthProperty().multiply(0.60));
        if (menuBox != null) menuBox.prefWidthProperty().bind(root.widthProperty().multiply(0.26));

        root.styleProperty().bind(Bindings.createStringBinding(
                () -> "-fx-font-size: "
                        + Math.round(Math.max(20, root.getHeight() * 0.045))
                        + "px;",
                root.heightProperty()
        ));
    }
    @FXML
    private void onBackToMenu(ActionEvent event) {
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/MainMenu.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Othello Game");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare MainMenu.fxml");
        }
    }
    
    @FXML
    private void onPlay(ActionEvent event) {
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/Play.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Play");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Play.fxml");
        }
    }

    @FXML
    private void onReplays(ActionEvent event) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource("Replays.fxml"));
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();
            SceneNavigator.show(stage, page, "Othello - Replays");
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Replays.fxml");
        }
    }

    @FXML
    private void onCredits(ActionEvent event) {
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/CreditsPage.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Crediti");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare CreditsPage.fxml");
        }
    }

@FXML
    private void onSettings(ActionEvent event) {
        javafx.stage.Window owner = ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        SettingsDialog.show(owner);
    }

 @FXML
    private void onCloseSettings() {
        if (settingsOverlay != null) {
            settingsOverlay.setVisible(false);
            settingsOverlay.setManaged(false);
        }
    }


    @FXML
    private void onExit() {
        Platform.exit();
    }

    @FXML
    private void NewGame(ActionEvent event){
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/NewGame.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "New Game");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare NewGame.fxml");
        }
    }
    @FXML
    private void LoadGame(){

    }
    @FXML
    private void Skins(ActionEvent event){
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/Skins.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Skins");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Skins.fxml");
        }
    }
    @FXML
    private void NewGamePlayerVsPlayer(ActionEvent event){
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/GamePlayerVsPlayer.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Game");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Game.fxml");
        }
    }
    @FXML
    private void NewGamePlayerVsBot(ActionEvent event){
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/Difficulty.fxml"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Game");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Game.fxml");
        }
    }
    @FXML
    private void GamePlayerVsBot(ActionEvent event){
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource(
                            "/com/othello/view/"
                    )
            );

            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();

            SceneNavigator.show(finestra, pagina, "Game");

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Game.fxml");
        }
    }
    @FXML
    private void onSelectDifficulty(ActionEvent event) {
        try {
            Button button = (Button) event.getSource();
            Difficulty selectedDifficulty = Difficulty.valueOf((String) button.getUserData());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("GamePlayerVsBot.fxml"));
            Parent page = loader.load();
            GamePlayerVsBotController controller = loader.getController();
            controller.setDifficulty(selectedDifficulty);

            Stage stage = (Stage) button.getScene().getWindow();
            SceneNavigator.show(stage, page, "Othello - Partita contro il Bot");
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
            System.err.println("Impossibile avviare la partita con il bot.");
        }
    }
}
