package com.checkers.model;

/**
 * Represents the two player and piece colors in Checkers.
 * forwardDirection is the row step of an ordinary piece: white moves up (+1), black down (-1).
 */
public enum PieceColor {
    WHITE(1),
    BLACK(-1);

    private final int forwardDirection;

    PieceColor(int forwardDirection) {
        this.forwardDirection = forwardDirection;
    }

    public int getForwardDirection() {
        return forwardDirection;
    }

    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}