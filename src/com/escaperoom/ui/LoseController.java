package com.escaperoom.ui;

import com.escaperoom.game.Game;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class LoseController {

    @FXML private Label statsLabel;
    @FXML private Button restartBtn;
    @FXML private Button quitBtn;

    @FXML
    public void initialize() {

        // ✅ Play lose sound once
        SoundManager.playLose();

        Game game = MainFX.getGame();

        if (game != null) {
            int hintsUsed = 3 - game.getHintsRemaining();
            statsLabel.setText("💀 Time is over...  |  Hints used: " + hintsUsed);
        } else {
            statsLabel.setText("💀 Time is over...");
        }

        restartBtn.setOnAction(e -> {
            SoundManager.playClick();
            restartGame();
        });

        quitBtn.setOnAction(e -> {
            SoundManager.playClick();
            quit();
        });
    }

    private void restartGame() {
        try {
            Game newGame = new Game();
            MainFX.setGame(newGame);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("Menu.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) restartBtn.getScene().getWindow();
            stage.setTitle("Escape Room - Menu");
            stage.setScene(scene);
            stage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void quit() {
        Stage stage = (Stage) quitBtn.getScene().getWindow();
        stage.close();
    }
}
