package com.escaperoom.ui;

import com.escaperoom.game.Game;
import com.escaperoom.game.PlayingState;
import com.escaperoom.player.Player;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MenuController {

    @FXML private Button startBtn;
    @FXML private Button quitBtn;
    @FXML private Button howBtn;
    @FXML private TextField nameField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {

        startBtn.setOnAction(e -> {
            SoundManager.playClick();
            startGame();
        });

        howBtn.setOnAction(e -> {
            SoundManager.playClick();
            showHowToPlay();
        });

        quitBtn.setOnAction(e -> {
            SoundManager.playClick();
            Stage st = (Stage) quitBtn.getScene().getWindow();
            st.close();
        });
    }

    private void startGame() {

        String name = (nameField == null) ? "" : nameField.getText();

        if (name == null || name.isBlank()) {
            if (errorLabel != null) errorLabel.setText("Please enter a name.");
            return;
        }

        try {
            Game game = MainFX.getGame();

            game.setPlayer(new Player(name));
            game.createRoom();
            game.changeState(new PlayingState());

            FXMLLoader loader = new FXMLLoader(getClass().getResource("GameWindow.fxml"));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) startBtn.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Escape Room - Room 1");
            stage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
            if (errorLabel != null) errorLabel.setText("Error loading game window.");
        }
    }

    // ✅ PRO HOW TO PLAY POPUP (Card + Scroll + Fade)
    private void showHowToPlay() {

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("How To Play");

        // ✅ Background root
        StackPane root = new StackPane();
        root.getStyleClass().add("how-root");

        // ✅ Card panel
        VBox card = new VBox(14);
        card.getStyleClass().add("how-panel");
        card.setAlignment(Pos.TOP_LEFT);
        card.setMaxWidth(520);
        card.setPadding(new Insets(22));

        Label title = new Label("HOW TO PLAY");
        title.getStyleClass().add("how-title");

        Label sub = new Label("Escape the room before time runs out.");
        sub.getStyleClass().add("how-subtitle");

        // ✅ Content text (better formatting)
        Label content = new Label(
                "🎯 Objective\n" +
                        "• Solve puzzles to collect items.\n" +
                        "• Use items to unlock new puzzles.\n" +
                        "• Open the chest and find the DOOR KEY.\n\n" +

                        "🔐 CODE Puzzle\n" +
                        "• Enter the correct 4-digit code.\n" +
                        "• Reward: KEY\n\n" +

                        "🗝 Drawer Puzzle\n" +
                        "• Requires the KEY.\n" +
                        "• Answer is a word (hint: the drawer label).\n" +
                        "• Reward: UV LIGHT\n\n" +

                        "🔦 UV Puzzle\n" +
                        "• Select UV Light from inventory.\n" +
                        "• The wall reveals a hidden word.\n" +
                        "• Reward: CHEST KEY\n\n" +

                        "🧰 Chest\n" +
                        "• SELECT the CHEST KEY in inventory, then click the chest.\n" +
                        "• Reward: DOOR KEY → WIN\n\n" +

                        "💡 Hints\n" +
                        "• You have 3 hints.\n" +
                        "• They change depending on your progress.\n\n" +

                        "⏳ Timer\n" +
                        "• If time reaches 00:00 → you lose."
        );
        content.getStyleClass().add("how-text");
        content.setWrapText(true);

        ScrollPane scroll = new ScrollPane(content);
        scroll.getStyleClass().add("how-scroll");
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(280);

        Button close = new Button("CLOSE");
        close.getStyleClass().add("menu-btn");
        close.setMaxWidth(Double.MAX_VALUE);
        close.setOnAction(e -> popup.close());

        card.getChildren().addAll(title, sub, scroll, close);
        root.getChildren().add(card);

        Scene sc = new Scene(root, 600, 480);
        sc.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        popup.setScene(sc);
        popup.setResizable(false);

        // ✅ Fade In animation
        FadeTransition ft = new FadeTransition(Duration.millis(250), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        popup.showAndWait();
    }
}
