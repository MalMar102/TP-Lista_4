package com.checkers.model;

import java.util.Objects;

/**
 * Represents zero-based board coordinates (0-7).
 * Notation: column letter + row digit, e.g. "A1" = (row 0, col 0), "H8" = (row 7, col 7).
 */
public class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    // Checks if coordinates lie within an 8x8 board
    public boolean isValid(int boardSize) {
        return row >= 0 && row < boardSize && col >= 0 && col < boardSize;
    }

    /** Parses notation like "A3" (case-insensitive). Throws IllegalArgumentException if malformed. */
    public static Position fromNotation(String text) {
        if (text == null || text.length() != 2) {
            throw new IllegalArgumentException("Invalid field: " + text);
        }
        int col = Character.toUpperCase(text.charAt(0)) - 'A';
        int row = text.charAt(1) - '1';
        Position position = new Position(row, col);
        if (!position.isValid(Board.SIZE)) {
            throw new IllegalArgumentException("Field outside the board: " + text);
        }
        return position;
    }

    // Value object: two positions with the same coordinates are equal
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position other = (Position) o;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    // Human-readable notation, e.g. (2,0) -> "A3"
    @Override
    public String toString() {
        return "" + (char) ('A' + col) + (row + 1);
    }
}