package com.escaperoom.ui;

import com.escaperoom.game.Game;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class WinController {

    @FXML private Label statsLabel;
    @FXML private Button restartBtn;
    @FXML private Button quitBtn;

    // ✅ Background image for responsive binding
    @FXML private ImageView bgImage;

    @FXML
    public void initialize() {

        // ✅ Play win sound once
        SoundManager.playWin();

        // ✅ Responsive background binding
        Platform.runLater(() -> {
            if (bgImage != null && bgImage.getScene() != null) {
                bgImage.fitWidthProperty().bind(bgImage.getScene().widthProperty());
                bgImage.fitHeightProperty().bind(bgImage.getScene().heightProperty());
            }
        });

        Game game = MainFX.getGame();

        if (game != null) {
            int hintsUsed = 3 - game.getHintsRemaining();
            String timeLeft = game.getTimeRemainingFormatted();
            statsLabel.setText("🏆 Time left: " + timeLeft + "   |   Hints used: " + hintsUsed);
        } else {
            statsLabel.setText("🏆 Victory!");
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
