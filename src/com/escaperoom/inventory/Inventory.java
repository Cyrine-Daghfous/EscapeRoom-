package com.escaperoom.inventory;

import com.escaperoom.items.Item;
import java.util.ArrayList;
import java.util.List;

public class Inventory {

    private final List<Item> items = new ArrayList<>();

    // ✅ normalisation (Key -> key, UV Light -> uv_light)
    private String normalize(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase()
                .replace(" ", "_");
    }

    public void addItem(Item item) {
        if (item == null) return;

        // ✅ éviter doublons
        if (hasItem(item.getName())) return;

        items.add(item);
    }

    public void removeItem(Item item) {
        if (item == null) return;
        items.remove(item);
    }

    public boolean hasItem(String name) {
        String n = normalize(name);
        if (n.isBlank()) return false;

        for (Item it : items) {
            if (normalize(it.getName()).equals(n)) {
                return true;
            }
        }
        return false;
    }

    public Item getItemByName(String name) {
        String n = normalize(name);
        if (n.isBlank()) return null;

        for (Item it : items) {
            if (normalize(it.getName()).equals(n)) {
                return it;
            }
        }
        return null;
    }

    public boolean removeItemByName(String name) {
        Item it = getItemByName(name);
        if (it != null) {
            items.remove(it);
            return true;
        }
        return false;
    }

    public List<Item> getItems() {
        return items;
    }
}
