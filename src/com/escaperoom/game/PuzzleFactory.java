package com.escaperoom.game;

import com.escaperoom.room.Puzzle;

public class PuzzleFactory {

    public Puzzle createPuzzle(String type) {

        switch (type.toLowerCase()) {

            case "code":
                return new Puzzle(
                        "code",
                        "A 4-digit lock is on the door. Enter the correct code.",
                        "1234",
                        null,
                        "key"
                );

            case "drawer":
                return new Puzzle(
                        "drawer",
                        "A locked drawer. It has a faded label that says: \"OPEN ME\". You need the KEY and the correct word.",
                        "OPEN",
                        "key",
                        "uv_light"
                );

            case "uv":
                return new Puzzle(
                        "uv",
                        "A hidden message is written on the wall... Use UV Light to reveal it.",
                        "HELP",
                        "uv_light",
                        "chest_key"
                );

            default:
                return new Puzzle("unknown", "Unknown puzzle.");
        }
    }
}
