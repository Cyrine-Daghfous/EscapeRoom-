package com.escaperoom.player;

import com.escaperoom.inventory.Inventory;
import com.escaperoom.items.Item;

public class Player {

    private final String name;
    private final Inventory inventory;

    public Player(String name) {
        this.name = (name == null || name.isBlank()) ? "Player" : name.trim();
        this.inventory = new Inventory();
    }

    public void pickItem(Item item) {
        if (item == null) return;
        inventory.addItem(item);
    }

    public void useItem(Item item) {
        if (item == null) return;
        item.use();
    }

    public boolean hasItem(String name) {
        return inventory.hasItem(name);
    }

    public boolean consumeItem(String name) {
        return inventory.removeItemByName(name);
    }

    public Inventory getInventory() {
        return inventory;
    }

    public String getName() {
        return name;
    }
}
