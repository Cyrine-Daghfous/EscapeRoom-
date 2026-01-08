package com.escaperoom.room;

import com.escaperoom.player.Player;

public interface GameComponent {
    void update();
    void interact(Player player);
}
