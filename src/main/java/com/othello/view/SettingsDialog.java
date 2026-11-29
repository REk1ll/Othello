package com.othello.view;

import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Finestra delle impostazioni audio richiamabile da ogni schermata. */
public final class SettingsDialog {
    private SettingsDialog() { }

    public static void show(Window owner) {
        AudioManager.MusicTrack oldTrack = AudioManager.getSelectedTrack();
        double oldMusicVolume = AudioManager.getMusicVolume();
        double oldEffectsVolume = AudioManager.getEffectsVolume();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Impostazioni audio");
        dialog.setHeaderText("Musica ed effetti sonori");
        if (owner != null) dialog.initOwner(owner);

        ButtonType save = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(save, ButtonType.CANCEL);

        ComboBox<AudioManager.MusicTrack> musicChoices = new ComboBox<>();
        musicChoices.getItems().setAll(AudioManager.MusicTrack.values());
        musicChoices.setValue(oldTrack);
        musicChoices.setMaxWidth(Double.MAX_VALUE);

        Slider musicVolume = volumeSlider(oldMusicVolume);
        Slider effectsVolume = volumeSlider(oldEffectsVolume);
        Label musicValue = new Label(percent(oldMusicVolume));
        Label effectsValue = new Label(percent(oldEffectsVolume));
        musicVolume.valueProperty().addListener((obs, oldValue, newValue) -> musicValue.setText(percent(newValue.doubleValue() / 100)));
        effectsVolume.valueProperty().addListener((obs, oldValue, newValue) -> effectsValue.setText(percent(newValue.doubleValue() / 100)));

        VBox content = new VBox(8,
                new Label("Musica"), musicChoices,
                new Label("Volume musica"), withValue(musicVolume, musicValue),
                new Label("Volume effetti"), withValue(effectsVolume, effectsValue));
        content.setPadding(new Insets(8, 4, 4, 4));
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(430);
        dialog.getDialogPane().getStylesheets().add(
                SettingsDialog.class.getResource("/com/othello/view/main_menu.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("audio-settings-dialog");

        musicChoices.setOnAction(event -> {
            AudioManager.startMusic(musicChoices.getValue());
            AudioManager.saveSettings(musicChoices.getValue(), musicVolume.getValue() / 100, effectsVolume.getValue() / 100);
        });

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == save) {
            AudioManager.saveSettings(musicChoices.getValue(), musicVolume.getValue() / 100, effectsVolume.getValue() / 100);
        } else {
            AudioManager.saveSettings(oldTrack, oldMusicVolume, oldEffectsVolume);
        }
    }

    private static Slider volumeSlider(double value) {
        Slider slider = new Slider(0, 100, value * 100);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit(25);
        slider.setBlockIncrement(5);
        slider.setMaxWidth(Double.MAX_VALUE);
        return slider;
    }

    private static Node withValue(Slider slider, Label value) {
        javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(10, slider, value);
        javafx.scene.layout.HBox.setHgrow(slider, javafx.scene.layout.Priority.ALWAYS);
        return box;
    }

    private static String percent(double value) { return Math.round(value * 100) + "%"; }
}
