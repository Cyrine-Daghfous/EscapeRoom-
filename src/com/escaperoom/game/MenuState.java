package com.escaperoom.game;

public class MenuState implements GameState {

    @Override
    public void enter(Game game) {
        game.getLogger().log("STATE", "Entrée en MenuState (menu principal)");
    }

    @Override
    public void update(Game game) {
        // La GUI déclenche le passage en PlayingState via un bouton "Start"
    }

    @Override
    public void exit(Game game) {
        game.getLogger().log("STATE", "Sortie de MenuState");
    }
}
