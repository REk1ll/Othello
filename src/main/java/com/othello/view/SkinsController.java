package com.othello.view;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class SkinsController {

    @FXML private ToggleGroup skinGroup;
    @FXML private RadioButton radioSkinDefault;
    @FXML private RadioButton radioSkinEva;
    @FXML private RadioButton radioSkinHeavenHell;

    @FXML private ImageView lockSkinEva;
    @FXML private ImageView lockSkinHeavenHell;
    @FXML private javafx.scene.control.Label evaStatus;
    @FXML private javafx.scene.control.Label heavenHellStatus;

    @FXML
    public void initialize() {
        boolean evaSbloccata = BoardSkinManager.isUnlocked(BoardSkinManager.Skin.EVA01);
        boolean heavenHellSbloccata = BoardSkinManager.isUnlocked(BoardSkinManager.Skin.HEAVEN_HELL);
        radioSkinEva.setDisable(!evaSbloccata);
        radioSkinHeavenHell.setDisable(!heavenHellSbloccata);
        lockSkinEva.setVisible(!evaSbloccata);
        lockSkinEva.setManaged(!evaSbloccata);
        lockSkinHeavenHell.setVisible(!heavenHellSbloccata);
        lockSkinHeavenHell.setManaged(!heavenHellSbloccata);
        evaStatus.setText(evaSbloccata ? "Sbloccata" : "Sbloccabile battendo il bot a Medio");
        evaStatus.setTextFill(evaSbloccata ? Color.LIGHTGREEN : Color.RED);
        heavenHellStatus.setText(heavenHellSbloccata ? "Sbloccata" : "Sbloccabile battendo il bot a Difficile");
        heavenHellStatus.setTextFill(heavenHellSbloccata ? Color.LIGHTGREEN : Color.RED);

        BoardSkinManager.Skin selected = BoardSkinManager.getSelected();
        switch (selected) {
            case CLASSIC -> radioSkinDefault.setSelected(true);
            case EVA01 -> radioSkinEva.setSelected(true);
            case HEAVEN_HELL -> radioSkinHeavenHell.setSelected(true);
        }

        skinGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == radioSkinDefault) BoardSkinManager.select(BoardSkinManager.Skin.CLASSIC);
            else if (newToggle == radioSkinEva) BoardSkinManager.select(BoardSkinManager.Skin.EVA01);
            else if (newToggle == radioSkinHeavenHell) BoardSkinManager.select(BoardSkinManager.Skin.HEAVEN_HELL);
        });
    }

    /**
     * Sblocca la skin Eva01, rendendola selezionabile e rimuovendo il lucchetto.
     */
    public void unlockSkinEva() {
        radioSkinEva.setDisable(false);
        lockSkinEva.setVisible(false);
        lockSkinEva.setManaged(false);
    }

    /**
     * Sblocca la skin Heaven & Hell, rendendola selezionabile e rimuovendo il lucchetto.
     */
    public void unlockSkinHeavenHell() {
        radioSkinHeavenHell.setDisable(false);
        lockSkinHeavenHell.setVisible(false);
        lockSkinHeavenHell.setManaged(false);
    }

    @FXML
    private void onBackToMenu(ActionEvent event) {
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource("/com/othello/view/Play.fxml")
            );
            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();
            SceneNavigator.show(finestra, pagina, "Play");
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile tornare al MainMenu.fxml");
        }
    }
}
