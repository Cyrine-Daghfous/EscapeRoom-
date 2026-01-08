package com.escaperoom.ui;

import com.escaperoom.game.Game;
import com.escaperoom.game.PlayingState;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class PauseController {

    @FXML private Button resumeBtn;
    @FXML private Button restartBtn;
    @FXML private Button quitBtn;
    @FXML private Label tipLabel;

    private Game game;

    @FXML
    private void initialize() {
        game = MainFX.getGame();

        resumeBtn.setOnAction(e -> resume());
        restartBtn.setOnAction(e -> restart());
        quitBtn.setOnAction(e -> quit());
    }

    private void resume() {
        try {
            game.getLogger().log("UI", "Resume");

            // ✅ On repasse en PlayingState
            game.changeState(new PlayingState());

            FXMLLoader loader = new FXMLLoader(getClass().getResource("GameWindow.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) resumeBtn.getScene().getWindow();
            stage.setTitle("Escape Room - Playing");
            stage.setScene(scene);
            stage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void restart() {
        try {
            // ✅ Restart propre : nouveau jeu complet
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
