package com.escaperoom.game;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Logger {

    private String lastMessage = "";
    private String stickyMessage = "";
    private long stickyUntil = 0;

    public void log(String tag, String message) {

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String full = "[" + tag.toUpperCase() + "] " + message;

        // console log
        System.out.println(time + " " + full);

        // UI log
        lastMessage = full;

        // ✅ sticky hint / important messages
        if (tag.equalsIgnoreCase("HINT") || message.contains("Hint:")) {
            stickyMessage = full;
            stickyUntil = System.currentTimeMillis() + 3000; // 3 sec
        }
    }

    public String getLastMessage() {

        // ✅ return sticky hint if active
        if (!stickyMessage.isBlank() && System.currentTimeMillis() < stickyUntil) {
            return stickyMessage;
        }

        return lastMessage;
    }
}
