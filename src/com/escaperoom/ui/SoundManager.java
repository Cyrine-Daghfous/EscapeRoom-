package com.escaperoom.ui;

import javafx.scene.media.AudioClip;

public class SoundManager {

    private static AudioClip click;
    private static AudioClip win;
    private static AudioClip lose;

    static {
        try {
            click = new AudioClip(SoundManager.class.getResource("sounds/click.wav").toExternalForm());
            win = new AudioClip(SoundManager.class.getResource("sounds/win.wav").toExternalForm());
            lose = new AudioClip(SoundManager.class.getResource("sounds/lose.wav").toExternalForm());
        } catch (Exception e) {
            System.out.println("⚠️ Sound loading failed: " + e.getMessage());
        }
    }

    public static void playClick() {
        if (click != null) click.play();
    }

    public static void playWin() {
        if (win != null) win.play();
    }

    public static void playLose() {
        if (lose != null) lose.play();
    }
}
