package com.escaperoom.game;

public class PauseState implements GameState {

    @Override
    public void enter(Game game) {
        game.getLogger().log("STATE", "Entrée en PauseState (pause)");
    }

    @Override
    public void update(Game game) {
        // Rien : le timer ne doit pas descendre pendant la pause
    }

    @Override
    public void exit(Game game) {
        game.getLogger().log("STATE", "Sortie de PauseState (reprise)");
    }
}
