package com.checkers.model;

/**
 * Represents a single square on the board.
 */
public class Field {
    private final Position position;
    private final boolean dark;
    private Piece piece;

    public Field(Position position, boolean dark) {
        this.position = position;
        this.dark = dark;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isDark() {
        return dark;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public boolean isEmpty() {
        return piece == null;
    }
}