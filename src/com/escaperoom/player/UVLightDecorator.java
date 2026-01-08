package com.escaperoom.player;

public class UVLightDecorator extends PlayerDecorator {

    public UVLightDecorator(Player wrappedPlayer) {
        super(wrappedPlayer);
    }

    public boolean hasUV() {
        return true;
    }
}
