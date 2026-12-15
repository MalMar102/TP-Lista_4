package com.checkers.network;

public final class Protocol {
    public static final int DEFAULT_PORT = 5555;

    public static final String MOVE = "MOVE";

    public static final String ROLE = "ROLE";
    public static final String WAIT = "WAIT";
    public static final String START = "START";
    public static final String BOARD = "BOARD";
    public static final String TURN = "TURN";
    public static final String MOVED = "MOVED";
    public static final String REJECTED = "REJECTED";
    public static final String GAME_OVER = "GAMEOVER";
    public static final String OPPONENT_LEFT = "OPPONENT_LEFT";
    public static final String DISCONNECTED = "DISCONNECTED";

    public static final String BAD_FORMAT = "BAD_FORMAT";
    public static final String UNKNOWN_COMMAND = "UNKNOWN_COMMAND";
    public static final String WAITING_FOR_OPPONENT = "WAITING_FOR_OPPONENT";
    public static final String SESSION_UNAVAILABLE = "SESSION_UNAVAILABLE";

    public static final String NO_WINNER = "NONE";

    private Protocol() {
    }

    public static String message(String command, String argument) {
        if (argument == null || argument.isEmpty()) {
            return command;
        }
        return command + " " + argument;
    }

    public static String command(String line) {
        if (line == null) {
            return "";
        }
        int space = line.indexOf(' ');
        return space < 0 ? line : line.substring(0, space);
    }

    public static String argument(String line) {
        if (line == null) {
            return "";
        }
        int space = line.indexOf(' ');
        return space < 0 ? "" : line.substring(space + 1);
    }

    public static String escape(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '\\') {
                result.append("\\\\");
            } else if (c == '\n') {
                result.append("\\n");
            } else if (c != '\r') {
                result.append(c);
            }
        }
        return result.toString();
    }

    public static String unescape(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                result.append(next == 'n' ? '\n' : next);
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
