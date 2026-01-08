package com.escaperoom.room;

import com.escaperoom.items.Item;
import com.escaperoom.player.Player;

import java.util.ArrayList;
import java.util.List;

public class Furniture implements GameComponent {

    private final String name;
    private final List<Item> items = new ArrayList<>();

    private boolean opened = false;
    private String requiredKey = null;

    public Furniture(String name) {
        this.name = name;
    }

    // ✅ meuble verrouillé
    public void setRequiredKey(String keyName) {
        this.requiredKey = keyName;
    }

    @Override
    public void update() {
        // rien
    }

    @Override
    public void interact(Player player) {

        if (player == null) return;

        // ✅ déjà ouvert
        if (opened) {
            System.out.println("📦 The " + name + " is already opened and empty.");
            return;
        }

        // ✅ vide MAIS pas encore ouvert (cas rare)
        if (items.isEmpty()) {
            System.out.println("📦 The " + name + " contains nothing.");
            opened = true;
            return;
        }

        // ✅ meuble verrouillé
        if (requiredKey != null && !player.getInventory().hasItem(requiredKey)) {
            System.out.println("🔒 You need the " + requiredKey + " to open the " + name + "!");
            return;
        }

        // ✅ utiliser la clé (optionnel : usage unique)
        if (requiredKey != null) {
           // player garde la clé
            System.out.println("🔑 " + requiredKey + " used to open the " + name + ".");
        }

        // ✅ récupérer les items
        for (Item it : items) {
            player.pickItem(it);
        }

        items.clear();
        opened = true;

        System.out.println("✅ You collected everything inside the " + name + "!");
    }

    public void addItem(Item item) {
        if (item != null) items.add(item);
    }

    public String getName() {
        return name;
    }

    public boolean isOpened() {
        return opened;
    }

    public String getRequiredKey() {
        return requiredKey;
    }
}
