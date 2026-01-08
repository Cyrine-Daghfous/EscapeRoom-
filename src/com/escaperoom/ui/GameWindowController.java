package com.escaperoom.ui;

import com.escaperoom.game.Game;
import com.escaperoom.game.PauseState;
import com.escaperoom.items.Item;
import com.escaperoom.room.Furniture;
import com.escaperoom.room.GameComponent;
import com.escaperoom.room.Puzzle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;


public class GameWindowController {

    // HUD
    @FXML private Label playerLabel;
    @FXML private Label timerLabel;
    @FXML private Label hintsLabel;
    @FXML private Label uvLabel;
    @FXML private Label logLabel;
    @FXML private Label objectiveLabel;

    // Solved tags
    @FXML private Label codeSolvedLabel;
    @FXML private Label uvSolvedLabel;
    @FXML private Label drawerSolvedLabel;
    @FXML private Label chestSolvedLabel;

    // Buttons
    @FXML private Button hintBtn;
    @FXML private Button pauseBtn;
    @FXML private Button puzzleCodeBtn;
    @FXML private Button puzzleUvBtn;
    @FXML private Button puzzleDrawerBtn;
    @FXML private Button chestBtn;

    // Room elements
    @FXML private ImageView roomImage;
    @FXML private ImageView uvClueImage;
    @FXML private Pane uvOverlay;
    @FXML private Pane clickLayer;
    @FXML private StackPane viewport;
    @FXML private Group roomGroup;
    @FXML private Pane roomRoot;

    


    // Inventory
    @FXML private HBox inventoryBox;

    private Game game;
    private Timeline loop;

    // ✅ NEW: selected item in inventory (needed for chest rule)
    private String selectedItem = null;

    @FXML
    public void initialize() {

        game = MainFX.getGame();

        if (game == null || game.getPlayer() == null) {
            System.out.println("⚠️ Game or Player is null. Return Menu.");
            return;
        }

        stopLoopSafely();

        playerLabel.setText("Player: " + game.getPlayer().getName());

        if (uvOverlay != null) {
            uvOverlay.setMouseTransparent(true);
            uvOverlay.setVisible(false);
        }

        if (uvClueImage != null) {
            uvClueImage.setMouseTransparent(true);
            uvClueImage.setVisible(false);
        }

        disableFocusOnHitboxes();
        Platform.runLater(() -> {
    setupResponsiveScaling();
});


        // ✅ CENTRAGE + background responsive
       Platform.runLater(() -> {

    if (roomRoot != null) {

        // ✅ clickLayer = same size as roomRoot
        clickLayer.prefWidthProperty().bind(roomRoot.widthProperty());
        clickLayer.prefHeightProperty().bind(roomRoot.heightProperty());

        // ✅ image follows roomRoot size
        roomImage.fitWidthProperty().bind(roomRoot.widthProperty());
        roomImage.fitHeightProperty().bind(roomRoot.heightProperty());

        // ✅ uvOverlay follows roomRoot size
        uvOverlay.prefWidthProperty().bind(roomRoot.widthProperty());
        uvOverlay.prefHeightProperty().bind(roomRoot.heightProperty());
    }
});


        setupButtons();
        startLoop();
        refreshUI();
    }

    private void disableFocusOnHitboxes() {
        puzzleCodeBtn.setFocusTraversable(false);
        puzzleUvBtn.setFocusTraversable(false);
        puzzleDrawerBtn.setFocusTraversable(false);
        chestBtn.setFocusTraversable(false);
        hintBtn.setFocusTraversable(false);
        pauseBtn.setFocusTraversable(false);
    }

    private void setupButtons() {

        hintBtn.setOnAction(e -> {
            SoundManager.playClick();
            game.useHint();
            refreshUI();
        });

        pauseBtn.setOnAction(e -> {
            SoundManager.playClick();
            game.getLogger().log("UI", "Game paused.");
            game.changeState(new PauseState());

            stopLoopSafely();
            switchScene("Pause.fxml", "Paused");
        });

        puzzleCodeBtn.setOnAction(e -> openPuzzlePopup("code"));
        puzzleUvBtn.setOnAction(e -> openPuzzlePopup("uv"));
        puzzleDrawerBtn.setOnAction(e -> openPuzzlePopup("drawer"));

        // ✅ CHEST NOW REQUIRES CHEST_KEY TO BE SELECTED
        chestBtn.setOnAction(e -> {
            SoundManager.playClick();

            Furniture chest = findFurniture("chest");
            if (chest == null) {
                game.getLogger().log("UI", "Chest not found.");
                refreshUI();
                return;
            }

            // 🚨 must select chest_key first
            if (selectedItem == null || !selectedItem.equalsIgnoreCase("chest_key")) {
                game.getLogger().log("HINT", "🔒 You must SELECT the CHEST KEY in the inventory first!");
                refreshUI();
                return;
            }

            chest.interact(game.getPlayer());
            selectedItem = null; // reset after use

            if (chest.isOpened()) {
                game.getLogger().log("UI", "🔓 Chest opened! Items collected.");
            } else {
                game.getLogger().log("UI", "🔒 The chest is locked. You need the CHEST KEY.");
            }

            refreshUI();
        });
    }

    private void startLoop() {
        loop = new Timeline(new KeyFrame(Duration.seconds(1), e -> {

            game.update();
            refreshUI();

            // ✅ WIN ONLY IF DOOR KEY IN INVENTORY
            if (game.getPlayer().hasItem("door_key")) {
                goWinScreen();
                return;
            }

            // ✅ LOSE if time over
            if (game.isTimeOver()) {
                goLoseScreen();
            }

        }));

        loop.setCycleCount(Timeline.INDEFINITE);
        loop.play();
    }

    private void stopLoopSafely() {
        if (loop != null) {
            loop.stop();
            loop = null;
        }
    }

    private Furniture findFurniture(String keyword) {
        if (game == null || game.getRoom() == null) return null;

        for (GameComponent c : game.getRoom().getComponents()) {
            if (c instanceof Furniture f) {
                if (f.getName().toLowerCase().contains(keyword.toLowerCase())) return f;
            }
        }
        return null;
    }

    private Puzzle getPuzzle(String type) {
        return (game == null) ? null : game.getPuzzleByType(type);
    }

    private void openPuzzlePopup(String type) {
        try {
            SoundManager.playClick();

            Puzzle p = getPuzzle(type);
            if (p != null && p.isSolved()) {
                game.getLogger().log("UI", "✅ Puzzle already solved.");
                refreshUI();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("PuzzlePopup.fxml"));
            Scene scene = new Scene(loader.load());

            PuzzlePopupController controller = loader.getController();
            controller.init(game, type, this::refreshUI);

            Stage popup = new Stage();
            popup.initOwner(timerLabel.getScene().getWindow());
            popup.initModality(Modality.APPLICATION_MODAL);
            popup.setTitle("Puzzle");
            popup.setScene(scene);
            popup.showAndWait();

        } catch (Exception ex) {
            ex.printStackTrace();
            game.getLogger().log("UI", "Error opening puzzle popup.");
        }
    }

    public void refreshUI() {
        if (game == null || game.getPlayer() == null) return;

        timerLabel.setText("Time: " + game.getTimeRemainingFormatted());
        hintsLabel.setText("Hints: " + game.getHintsRemaining());

        boolean uvOn = game.isUVActive();
        uvLabel.setText("UV: " + (uvOn ? "ON" : "OFF"));

        if (uvOverlay != null) uvOverlay.setVisible(uvOn);

        // ✅ image HELP visible seulement si UV est activé
        if (uvClueImage != null) uvClueImage.setVisible(uvOn);

        updateObjective();
        updateSolvedUI();

        // ✅ Keep HINT visible in log
        logLabel.setText(cleanLogForPlayer(game.getLogger().getLastMessage()));

        refreshInventory();
    }

    private void updateObjective() {
        if (objectiveLabel == null) return;

        if (game.getPlayer().hasItem("door_key")) {
            objectiveLabel.setText("✅ Objective complete: You found the DOOR KEY!");
            return;
        }

        boolean hasKey = game.getPlayer().hasItem("key");
        boolean hasUv = game.getPlayer().hasItem("uv_light") || game.isUVActive();
        boolean hasChestKey = game.getPlayer().hasItem("chest_key");

        if (!hasKey) {
            objectiveLabel.setText("Objective: Solve the CODE puzzle to find the KEY.");
        } else if (!hasUv) {
            objectiveLabel.setText("Objective: Use the KEY + OPEN to get the UV Light.");
        } else if (!hasChestKey) {
            objectiveLabel.setText("Objective: Turn ON UV Light and solve the UV puzzle to get the CHEST KEY.");
        } else {
            objectiveLabel.setText("Objective: SELECT chest key then open the chest to find the DOOR KEY!");
        }
    }

    private void updateSolvedUI() {

        Puzzle code = getPuzzle("code");
        Puzzle drawer = getPuzzle("drawer");
        Puzzle uv = getPuzzle("uv");
        Furniture chest = findFurniture("chest");

        boolean codeSolved = code != null && code.isSolved();
        boolean drawerSolved = drawer != null && drawer.isSolved();
        boolean uvSolved = uv != null && uv.isSolved();
        boolean chestOpened = chest != null && chest.isOpened();

        puzzleCodeBtn.setDisable(codeSolved);
        puzzleDrawerBtn.setDisable(drawerSolved);
        puzzleUvBtn.setDisable(uvSolved);

        if (codeSolvedLabel != null) codeSolvedLabel.setVisible(codeSolved);
        if (drawerSolvedLabel != null) drawerSolvedLabel.setVisible(drawerSolved);
        if (uvSolvedLabel != null) uvSolvedLabel.setVisible(uvSolved);
        if (chestSolvedLabel != null) chestSolvedLabel.setVisible(chestOpened);
    }

    private String cleanLogForPlayer(String last) {
        if (last == null || last.isBlank()) return "Explore the room...";

        // ✅ DO NOT remove [HINT]
        return last.replace("[STATE]", "")
                .replace("[ITEM]", "")
                .replace("[PUZZLE]", "")
                .replace("[DECORATOR]", "")
                .replace("[ERROR]", "")
                .replace("[INFO]", "")
                .trim();
    }

    private void refreshInventory() {

        if (inventoryBox == null) return;
        inventoryBox.getChildren().clear();

        for (Item it : game.getPlayer().getInventory().getItems()) {

            String name = it.getName();

            String pretty;
            if (name.equalsIgnoreCase("key")) pretty = "KEY";
            else if (name.equalsIgnoreCase("uv_light")) pretty = "UV LIGHT";
            else if (name.equalsIgnoreCase("chest_key")) pretty = "CHEST KEY";
            else if (name.equalsIgnoreCase("door_key")) pretty = "DOOR KEY";
            else pretty = name.toUpperCase();

            final String displayNameFinal = pretty;
            final String itemNameFinal = name;

            Label lbl = new Label(displayNameFinal);
            lbl.getStyleClass().add("inventory-item");

            lbl.setOnMouseClicked(e -> {
                SoundManager.playClick();

                if (itemNameFinal.equalsIgnoreCase("uv_light")) {
                    game.giveUVLight();
                    selectedItem = null;
                } else {
                    selectedItem = itemNameFinal;
                    game.getLogger().log("UI", "✅ Selected item: " + displayNameFinal);
                }

                refreshUI();
            });

            inventoryBox.getChildren().add(lbl);
        }
    }

    private void goWinScreen() {
        stopLoopSafely();
        SoundManager.playWin();
        switchScene("Win.fxml", "You Escaped!");
    }

    private void goLoseScreen() {
        stopLoopSafely();
        SoundManager.playLose();
        switchScene("Lose.fxml", "Time Over!");
    }

    private void switchScene(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage) timerLabel.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    private void setupResponsiveScaling() {

    if (viewport == null || roomGroup == null) return;

    final double baseWidth = 900;
    final double baseHeight = 520;

    viewport.widthProperty().addListener((obs, oldVal, newVal) -> applyScale(baseWidth, baseHeight));
    viewport.heightProperty().addListener((obs, oldVal, newVal) -> applyScale(baseWidth, baseHeight));

    applyScale(baseWidth, baseHeight);
}

private void applyScale(double baseWidth, double baseHeight) {

    double scaleX = viewport.getWidth() / baseWidth;
    double scaleY = viewport.getHeight() / baseHeight;

    double scale = Math.min(scaleX, scaleY);

    roomGroup.setScaleX(scale);
    roomGroup.setScaleY(scale);
}

}
