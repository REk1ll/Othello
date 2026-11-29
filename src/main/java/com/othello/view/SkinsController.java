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
import javafx.stage.Stage;

public class SkinsController {

    @FXML private ToggleGroup skinGroup;
    @FXML private RadioButton radioSkinDefault;
    @FXML private RadioButton radioSkinEva;
    @FXML private RadioButton radioSkinHeavenHell;

    @FXML private ImageView lockSkinEva;
    @FXML private ImageView lockSkinHeavenHell;

    @FXML
    public void initialize() {
        // Qui puoi inserire la logica di controllo iniziale.
        // Ad esempio, se le skin sono già state sbloccate in precedenza, 
        // puoi chiamare i metodi di sblocco qui dentro.
    }

    /**
     * Sblocca la skin Eva01, rendendola selezionabile e rimuovendo il lucchetto.
     */
    public void unlockSkinEva() {
        radioSkinEva.setDisable(false);
        lockSkinEva.setVisible(false);
    }

    /**
     * Sblocca la skin Heaven & Hell, rendendola selezionabile e rimuovendo il lucchetto.
     */
    public void unlockSkinHeavenHell() {
        radioSkinHeavenHell.setDisable(false);
        lockSkinHeavenHell.setVisible(false);
    }

    @FXML
    private void onBackToMenu(ActionEvent event) {
        try {
            Parent pagina = FXMLLoader.load(
                    getClass().getResource("/com/othello/view/MainMenu.fxml")
            );
            Stage finestra = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene()
                    .getWindow();
            finestra.setScene(new Scene(pagina));
            finestra.setTitle("Othello Game");
            finestra.show();
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            System.err.println("Impossibile tornare al MainMenu.fxml");
        }
    }
}
