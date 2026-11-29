package com.othello.view;
import java.io.IOException;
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

    @FXML
    private void initialize() {
        Font.loadFont(
                getClass().getResourceAsStream("fonts/FreeSerifBold.ttf"),
                12
        );

        logo.fitWidthProperty().bind(root.widthProperty().multiply(0.60));
        menuBox.prefWidthProperty().bind(root.widthProperty().multiply(0.26));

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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Othello Game");
            finestra.show();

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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Play");
            finestra.show();

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Play.fxml");
        }
    }

    @FXML
    private void onReplays() {
        // Apri lista replay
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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Crediti");
            finestra.show();

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare CreditsPage.fxml");
        }
    }

    @FXML
private void onSettings() {
    // Rende visibile il livello superiore del popup
    settingsOverlay.setVisible(true);
    settingsOverlay.setManaged(true);
}

@FXML
private void onCloseSettings() {
    // Nasconde il popup in sovrimpressione e torna al menu
    settingsOverlay.setVisible(false);
    settingsOverlay.setManaged(false);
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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("New Game");
            finestra.show();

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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Skins");
            finestra.show();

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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Game");
            finestra.show();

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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Game");
            finestra.show();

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

            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Game");
            finestra.show();

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile caricare Game.fxml");
        }
    }
    @FXML
    private void onSelectDifficulty(ActionEvent event) {
    try {
        // Recuperiamo il valore inserito nell'userData del bottone cliccato
        Button bottonePremuto = (Button) event.getSource();
        String stringaDifficolta = (String) bottonePremuto.getUserData();
        int livelloScelto = Integer.parseInt(stringaDifficolta);

        // Inizializziamo l'FXMLLoader per la pagina di gioco comune
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/othello/view/GamePlayerVsBot.fxml"));
        Parent pagina = loader.load();

        // Otteniamo il controller di quella pagina e passiamo il livello numerico
        // Sostituisci le due righe in rosso con questo blocco:
Object controllerGenerico = loader.getController();
try {
    java.lang.reflect.Method metodo = controllerGenerico.getClass()
            .getMethod("setLivelloDifficolta", int.class);
    metodo.invoke(controllerGenerico, livelloScelto);
} catch (Exception e) {
    e.printStackTrace();
    System.err.println("Impossibile impostare la difficoltà sul controller.");
}


        // Cambiamo la scena
        Stage finestra = (Stage) bottonePremuto.getScene().getWindow();
        finestra.setScene(new Scene(pagina));
        finestra.setTitle("Othello - Partita contro il Bot");
        finestra.show();

    } catch (IOException e) {
        e.printStackTrace();
        System.err.println("Impossibile caricare GamePlayerVsBot.fxml");
    }
}
}
