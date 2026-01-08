package com.escaperoom.game;

import com.escaperoom.room.Puzzle;

public class PlayingState implements GameState {

    // ✅ évite spam du message
    private boolean allSolvedLogged = false;

    @Override
    public void enter(Game game) {
        allSolvedLogged = false;
        game.getLogger().log("UI", "Game started. Explore the room!");
    }

    @Override
    public void update(Game game) {

        if (game == null || game.getPlayer() == null) return;

        // ✅ Timer tick
        game.tickOneSecond();

        // ✅ Composite update
        if (game.getRoom() != null) {
            game.getRoom().update();
        }

        // ✅ Lose condition
        if (game.isTimeOver()) {
            game.getLogger().log("UI", "⏳ Time is over!");
            game.changeState(new LoseState());
            return;
        }

        // ✅ WIN condition = door_key
        if (game.getPlayer().getInventory().hasItem("door_key")) {
            game.getLogger().log("UI", "🚪 You found the DOOR KEY! You escaped!");
            game.changeState(new WinState());
            return;
        }

        // ✅ Optional message when all puzzles solved (ONLY ONCE)
        if (game.getRoom() != null && !allSolvedLogged) {

            boolean allSolved = game.getRoom().getPuzzles()
                    .stream()
                    .allMatch(Puzzle::isSolved);

            if (allSolved) {
                allSolvedLogged = true;
                game.getLogger().log("UI", "✅ All puzzles solved! Now open the chest!");
            }
        }
    }

    @Override
    public void exit(Game game) {
        // nothing
    }
}
