package com.checkers.model;

/**
 * Encapsulates a move from a starting position to a target position.
 */
public class Move {
    private final Position from;
    private final Position to;

    public Move(Position from, Position to) {
        this.from = from;
        this.to = to;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public int getRowDifference() {
        return to.getRow() - from.getRow();
    }

    public int getColDifference() {
        return to.getCol() - from.getCol();
    }
}