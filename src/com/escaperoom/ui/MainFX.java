package com.escaperoom.ui;

import com.escaperoom.game.Game;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainFX extends Application {

    private static Game game;

    public static void main(String[] args) {
        game = new Game();
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("Menu.fxml"));
        Scene scene = new Scene(loader.load());

        // ✅ Anti bord noir : important
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

        stage.setTitle("Escape Room");

        // ✅ Icon (optionnel)
        try {
            stage.getIcons().add(new Image(getClass().getResourceAsStream("images/icon.png")));
        } catch (Exception ignored) {
            System.out.println("⚠️ Icon not found (images/icon.png). You can ignore this.");
        }

        stage.setScene(scene);

        // ✅ Resize OK + minimum size
        stage.setResizable(true);
        stage.setMinWidth(950);
        stage.setMinHeight(680);

        // ✅ Taille de départ PRO
        stage.setWidth(1000);
        stage.setHeight(700);

        // ✅ centre automatiquement
        stage.centerOnScreen();

        // ✅ Fullscreen (optionnel)
        // stage.setFullScreen(true);

        stage.show();
    }

    public static Game getGame() {
        return game;
    }

    public static void setGame(Game newGame) {
        game = newGame;
    }
}
