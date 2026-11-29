package com.othello.view;

import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Cambia schermata mantenendo la geometria e lo stato della finestra. */
final class SceneNavigator {
    private SceneNavigator() {
    }

    static void show(Stage stage, Parent page, String title) {
        boolean maximized = stage.isMaximized();
        boolean fullScreen = stage.isFullScreen();
        double width = stage.getWidth();
        double height = stage.getHeight();
        double x = stage.getX();
        double y = stage.getY();

        stage.setScene(new Scene(page));
        stage.setTitle(title);

        Platform.runLater(() -> {
            if (fullScreen) {
                stage.setFullScreen(true);
            } else if (maximized) {
                stage.setMaximized(true);
            } else {
                stage.setX(x);
                stage.setY(y);
                stage.setWidth(width);
                stage.setHeight(height);
            }
        });
    }
}
