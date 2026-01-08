package com.escaperoom.items;

public class SimpleItem extends Item {

    public SimpleItem(String name) {
        super(name, ""); // Appelle le constructeur de Item avec name et description vide
    }

    public SimpleItem(String name, String description) {
        super(name, description); // Constructeur avec description optionnelle
    }

    @Override
    public void use() {
        // Comportement simple (logique minimale)
        System.out.println("🧩 Utilisation de l'item : " + getName());
    }
}
