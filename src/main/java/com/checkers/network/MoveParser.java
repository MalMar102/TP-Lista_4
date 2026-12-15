package com.checkers.network;

import com.checkers.model.Move;
import com.checkers.model.Position;

public final class MoveParser {
    private MoveParser() {
    }

    public static Move parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Move is missing");
        }
        String[] parts = text.trim().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid move format: " + text);
        }
        return new Move(Position.fromNotation(parts[0].trim()), Position.fromNotation(parts[1].trim()));
    }

    public static String format(Move move) {
        return move.getFrom() + "-" + move.getTo();
    }
}
