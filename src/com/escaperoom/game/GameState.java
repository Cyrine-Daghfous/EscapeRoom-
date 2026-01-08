package com.escaperoom.game;

public interface GameState {
    void enter(Game game);
    void update(Game game);
    void exit(Game game);
}
