package com.escaperoom.room;

import com.escaperoom.items.SimpleItem;
import com.escaperoom.player.Player;
import com.escaperoom.player.UVLightDecorator;

public class Puzzle implements GameComponent {

    private final String type;
    private final String description;
    private final String expectedAnswer;
    private final String requiredItem;
    private final String rewardItem;

    private boolean solved = false;

    public Puzzle(String type, String description) {
        this(type, description, "", null, null);
    }

    public Puzzle(String type, String description,
                  String expectedAnswer,
                  String requiredItem,
                  String rewardItem) {

        this.type = (type == null) ? "unknown" : type.toLowerCase().trim();
        this.description = (description == null) ? "" : description;

        this.expectedAnswer = (expectedAnswer == null) ? "" : expectedAnswer.trim();
        this.requiredItem = (requiredItem == null) ? null : requiredItem.toLowerCase().trim();
        this.rewardItem = (rewardItem == null) ? null : rewardItem.toLowerCase().trim();
    }

    @Override
    public void update() {}

    @Override
    public void interact(Player player) {
        System.out.println("Puzzle selected: " + description);
    }

    public boolean trySolve(Player player, String answer) {

        if (solved) return true;
        if (player == null) return false;

        String a = (answer == null) ? "" : answer.trim();

        // ✅ REQUIRED ITEM check
        if (requiredItem != null && !requiredItem.isBlank()) {

            boolean hasRequired = player.getInventory().hasItem(requiredItem);

            if (requiredItem.equalsIgnoreCase("uv_light")) {
                hasRequired = hasRequired || (player instanceof UVLightDecorator);
            }

            if (!hasRequired) {
                System.out.println("❌ Missing required item: " + requiredItem);
                return false;
            }
        }

        // ✅ ANSWER check
        if (!expectedAnswer.isBlank()) {
            if (a.isBlank()) return false; // 🔥 IMPORTANT: no auto open anymore

            if (!a.equalsIgnoreCase(expectedAnswer)) {
                System.out.println("❌ Wrong answer for puzzle: " + type);
                return false;
            }
        }

        solve(player);
        return true;
    }

    private void solve(Player player) {
        solved = true;
        System.out.println("✅ Puzzle solved: " + type);

        if (rewardItem != null && !rewardItem.isBlank()) {

            SimpleItem reward = new SimpleItem(rewardItem, "Reward from puzzle: " + type);
            player.getInventory().addItem(reward);

            System.out.println("🎁 Reward received: " + rewardItem);
        }
    }

    public boolean isSolved() { return solved; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getRequiredItem() { return requiredItem; }
    public String getRewardItem() { return rewardItem; }
}
