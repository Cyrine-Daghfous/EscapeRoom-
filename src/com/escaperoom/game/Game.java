package com.escaperoom.game;

import com.escaperoom.player.Player;
import com.escaperoom.player.UVLightDecorator;
import com.escaperoom.room.Furniture;
import com.escaperoom.room.Puzzle;
import com.escaperoom.room.Room;

public class Game {

    private GameState currentState;
    private Room room;
    private Player player;

    private int timerSeconds;
    private int hintsRemaining;

    private final Logger logger = new Logger();
    private final ItemFactory itemFactory = new ItemFactory();
    private final PuzzleFactory puzzleFactory = new PuzzleFactory();

    public Game() {
        resetGame();
    }

    /* ==========================
       RESET GAME (PRO)
    =========================== */
    public void resetGame() {
        this.timerSeconds = 15 * 60;
        this.hintsRemaining = 3;
        this.room = null;
        this.player = null;
        this.currentState = null;
    }

    public void update() {
        if (currentState != null) currentState.update(this);
    }

    public void changeState(GameState newState) {
        String oldName = (currentState == null) ? "NONE" : currentState.getClass().getSimpleName();
        String newName = (newState == null) ? "NONE" : newState.getClass().getSimpleName();

        logger.log("STATE", oldName + " -> " + newName);

        if (currentState != null) currentState.exit(this);
        currentState = newState;
        if (currentState != null) currentState.enter(this);
    }

    /* ==========================
       GAMEPLAY
    =========================== */

    public void tickOneSecond() {
        if (timerSeconds > 0) timerSeconds--;
        if (timerSeconds == 0) {
            logger.log("TIMER", "Time is over!");
        }
    }

    public boolean isTimeOver() {
        return timerSeconds <= 0;
    }

    public int getHintsRemaining() {
        return hintsRemaining;
    }

    /* ==========================
       ✅ DYNAMIC HINTS PRO
    =========================== */
    public void useHint() {

        if (hintsRemaining <= 0) {
            logger.log("HINT", "❌ No hints remaining.");
            return;
        }

        hintsRemaining--;

        // Puzzles progression (plus intelligent que juste items)
        Puzzle codePuzzle = getPuzzleByType("code");
        Puzzle drawerPuzzle = getPuzzleByType("drawer");
        Puzzle uvPuzzle = getPuzzleByType("uv");

        boolean codeSolved = codePuzzle != null && codePuzzle.isSolved();
        boolean drawerSolved = drawerPuzzle != null && drawerPuzzle.isSolved();
        boolean uvSolved = uvPuzzle != null && uvPuzzle.isSolved();

        boolean hasKey = player.getInventory().hasItem("key");
        boolean hasUvLight = player.getInventory().hasItem("uv_light") || isUVActive();
        boolean hasChestKey = player.getInventory().hasItem("chest_key");
        boolean hasDoorKey = player.getInventory().hasItem("door_key");

        if (!codeSolved && !hasKey) {
            logger.log("HINT", "🔐 Hint: The correct code is 1234.");
            return;
        }

        if (codeSolved && hasKey && !drawerSolved && !hasUvLight) {
            logger.log("HINT", "🗝 Hint: Use the KEY on the drawer then type the faded word (OPEN).");
            return;
        }

        if (drawerSolved && hasUvLight && !uvSolved && !hasChestKey) {
            logger.log("HINT", "🟣 Hint: Activate UV Light and read the word revealed on the wall.");
            return;
        }

        if (uvSolved && hasChestKey && !hasDoorKey) {
            logger.log("HINT", "🧰 Hint: SELECT the CHEST KEY in inventory, then click the chest!");
            return;
        }

        logger.log("HINT", "✅ You're very close! Explore and interact with items.");
    }

    /* ==========================
       UV DECORATOR
    =========================== */
    public void giveUVLight() {
        if (player == null) return;

        if (!(player instanceof UVLightDecorator)) {
            player = new UVLightDecorator(player);
            logger.log("UI", "🔦 UV Light activated! Hidden clues are now visible.");
        } else {
            logger.log("UI", "🔦 UV Light is already ON.");
        }
    }

    public boolean isUVActive() {
        return player instanceof UVLightDecorator;
    }

    /* ==========================
       CREATE ROOM (FULL GAME)
    =========================== */
    public void createRoom() {
        logger.log("ROOM", "Creating room with progression...");

        room = new Room();

        // ✅ Puzzles (important: drawer expects OPEN)
        Puzzle code = puzzleFactory.createPuzzle("code");
        Puzzle drawer = puzzleFactory.createPuzzle("drawer");
        Puzzle uv = puzzleFactory.createPuzzle("uv");

        room.addComponent(code);
        room.addComponent(drawer);
        room.addComponent(uv);

        // ✅ Chest (final reward)
        Furniture chest = new Furniture("Wooden Chest");
        chest.setRequiredKey("chest_key");
        chest.addItem(itemFactory.createItem("door_key"));

        room.addComponent(chest);

        logger.log("ROOM", "Room ready: 3 puzzles + chest with DOOR KEY.");
    }

    /* ==========================
       GETTERS / SETTERS
    =========================== */
    public Room getRoom() {
        return room;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
        logger.log("PLAYER", "Player set: " + player.getName());
    }

    public Logger getLogger() {
        return logger;
    }

    public Puzzle getPuzzleByType(String type) {
        if (room == null) return null;
        return room.getPuzzles().stream()
                .filter(p -> p.getType().equalsIgnoreCase(type))
                .findFirst()
                .orElse(null);
    }

    public String getCurrentStateName() {
        return (currentState == null) ? "NONE" : currentState.getClass().getSimpleName();
    }

    public String getTimeRemainingFormatted() {
        int total = Math.max(0, timerSeconds);
        int minutes = total / 60;
        int seconds = total % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public int getTimeRemaining() {
        return timerSeconds;
    }
}
