package com.escaperoom.player;

import com.escaperoom.inventory.Inventory;
import com.escaperoom.items.Item;

public abstract class PlayerDecorator extends Player {

    protected Player wrappedPlayer;

    public PlayerDecorator(Player wrappedPlayer) {
        super(wrappedPlayer.getName());
        this.wrappedPlayer = wrappedPlayer;
    }

    @Override
    public void pickItem(Item item) {
        wrappedPlayer.pickItem(item);
    }

    @Override
    public void useItem(Item item) {
        wrappedPlayer.useItem(item);
    }

    @Override
    public Inventory getInventory() {
        return wrappedPlayer.getInventory(); // ✅ IMPORTANT : garde le même inventaire
    }

    @Override
    public boolean hasItem(String name) {
        return wrappedPlayer.hasItem(name);
    }

    @Override
    public boolean consumeItem(String name) {
        return wrappedPlayer.consumeItem(name);
    }

    public Player getWrappedPlayer() {
        return wrappedPlayer;
    }
}
