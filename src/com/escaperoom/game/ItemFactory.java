package com.escaperoom.game;

import com.escaperoom.items.Item;
import com.escaperoom.items.SimpleItem;

public class ItemFactory {

    public Item createItem(String type) {

        switch (type.toLowerCase()) {

            case "key":
                return new SimpleItem("key", "A small key.");

            case "uv_light":
                return new SimpleItem("uv_light", "A UV Light. Click it to activate.");

            case "chest_key":
                return new SimpleItem("chest_key", "A key to open the chest.");

            case "door_key":
                return new SimpleItem("door_key", "The final key to escape!");

            case "note":
                return new SimpleItem("note", "A mysterious note.");

            default:
                return new SimpleItem(type, "Unknown item.");
        }
    }
}
