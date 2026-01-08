package com.escaperoom.game;

public class WinState implements GameState {

    @Override
    public void enter(Game game) {
        game.getLogger().log("WIN", "✅ You escaped successfully!");
        game.getLogger().log("INFO", "Well done! All tasks completed.");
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
