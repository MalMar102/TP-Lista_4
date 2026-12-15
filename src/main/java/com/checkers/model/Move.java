package com.checkers.model;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move)) return false;
        Move other = (Move) o;
        return from.equals(other.from) && to.equals(other.to);
    }

    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }

    // Notation used on the wire and in the console, e.g. "A3-B4"
    @Override
    public String toString() {
        return from + "-" + to;
    }
}