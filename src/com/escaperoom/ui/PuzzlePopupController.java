package com.escaperoom.ui;

import com.escaperoom.game.Game;
import com.escaperoom.room.Puzzle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

public class PuzzlePopupController {

    @FXML private Label titleLabel;
    @FXML private Label descLabel;
    @FXML private Label infoLabel;
    @FXML private TextField answerField;
    @FXML private Button submitBtn;
    @FXML private Button closeBtn;

    private Game game;
    private Puzzle puzzle;
    private Runnable onCloseRefresh;

    public void init(Game game, String type, Runnable onCloseRefresh) {

        this.game = game;
        this.onCloseRefresh = (onCloseRefresh == null) ? () -> {} : onCloseRefresh;

        puzzle = game.getPuzzleByType(type);

        titleLabel.setText("PUZZLE: " + type.toUpperCase());

        if (puzzle == null) {
            descLabel.setText("❌ Puzzle not found.");
            submitBtn.setDisable(true);
            answerField.setDisable(true);
            return;
        }

        descLabel.setText(puzzle.getDescription());

        // ✅ Required + Reward
        String req = puzzle.getRequiredItem();
        String reward = puzzle.getRewardItem();
        String reqText = (req == null || req.isBlank()) ? "None" : req;
        String rewardText = (reward == null || reward.isBlank()) ? "None" : reward;

        infoLabel.setText("Required: " + reqText + "   |   Reward: " + rewardText);

        // ✅ If solved already
        if (puzzle.isSolved()) {
            descLabel.setText("✅ Already solved!");
            submitBtn.setDisable(true);
            answerField.setDisable(true);
        }

        submitBtn.setOnAction(e -> submit());
        closeBtn.setOnAction(e -> close());
    }

    private void submit() {

        if (puzzle == null) return;

        String input = (answerField.getText() == null) ? "" : answerField.getText().trim();

        // ✅ FOR ALL PUZZLES: answer must not be empty
        if (input.isBlank()) {
            descLabel.setText("⚠️ Please enter an answer.");
            return;
        }

        boolean ok = puzzle.trySolve(game.getPlayer(), input);

        if (ok) {

            game.getLogger().log("UI", "✅ Solved puzzle: " + puzzle.getType());
            descLabel.setText("✅ SOLVED! Reward added to inventory.");

            submitBtn.setDisable(true);
            answerField.setDisable(true);

            new Timeline(new KeyFrame(Duration.seconds(0.9), ev -> close())).play();

        } else {

            String t = puzzle.getType().toLowerCase();

            if (t.equals("drawer")) {

                // ✅ drawer error message depends on required key or wrong word
                if (!game.getPlayer().hasItem("key")) {
                    descLabel.setText("🔒 The drawer is locked. You need the KEY.");
                } else {
                    descLabel.setText("❌ Wrong word. The label says: \"OPEN ME\"...");
                }

            } else if (t.equals("uv")) {

                if (!game.isUVActive()) {
                    descLabel.setText("🟣 You can't see anything... Activate UV Light from inventory.");
                } else {
                    descLabel.setText("❌ Wrong answer. The hidden message says something...");
                }

            } else {
                descLabel.setText("❌ Wrong answer. Try again.");
            }

            game.getLogger().log("UI", "❌ Failed puzzle: " + puzzle.getType());
        }

        onCloseRefresh.run();
    }

    private void close() {
        onCloseRefresh.run();
        Stage st = (Stage) closeBtn.getScene().getWindow();
        st.close();
    }
}
