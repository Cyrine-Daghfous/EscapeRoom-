package com.escaperoom.game;

public class LoseState implements GameState {

    @Override
    public void enter(Game game) {
        game.getLogger().log("LOSE", "⏳ Time is over!");
        game.getLogger().log("INFO", "You failed to escape in time.");
    }

    @Override
    public void update(Game game) {
        // state final : rien
    }

    @Override
    public void exit(Game game) {
        // pas besoin
    }
}
