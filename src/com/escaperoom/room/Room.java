package com.escaperoom.room;

import com.escaperoom.player.Player;


import java.util.ArrayList;
import java.util.List;

public class Room {

    private List<GameComponent> components = new ArrayList<>();

    public void addComponent(GameComponent component) {
        components.add(component);
    }

    public void removeComponent(GameComponent component) {
        components.remove(component);
    }

    public void update() {
        for (GameComponent c : components) {
            c.update();
        }
    }

    public void interact(Player player) {
        // Dans une vraie GUI, on saura quel composant a été cliqué.
        // Ici, on appelle un composant spécifique plus tard.
    }

    public List<GameComponent> getComponents() {
        return components;
    }

    // ✅ NOUVELLE MÉTHODE : récupérer tous les puzzles
    public List<Puzzle> getPuzzles() {
        List<Puzzle> puzzles = new ArrayList<>();
        for (GameComponent c : components) {
            if (c instanceof Puzzle) {
                puzzles.add((Puzzle) c);
            }
        }
        return puzzles;
    }
}
