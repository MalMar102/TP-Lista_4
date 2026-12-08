package com.checkers.model;

/**
 * Represents a single checker piece on the board.
 */
public class Piece {
    private final PieceColor color;

    public Piece(PieceColor color) {
        this.color = color;
    }

    public PieceColor getColor() {
        return color;
    }
}