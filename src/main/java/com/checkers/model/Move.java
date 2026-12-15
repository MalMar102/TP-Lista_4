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

    /** True if the move is a two-square diagonal jump (a capture candidate). */
    public boolean isJump() {
        return Math.abs(getRowDifference()) == 2 && Math.abs(getColDifference()) == 2;
    }

    /** Field jumped over by a jump move (the one holding the captured piece). */
    public Position getJumpedPosition() {
        if (!isJump()) {
            throw new IllegalStateException("Not a jump: " + this);
        }
        return new Position((from.getRow() + to.getRow()) / 2, (from.getCol() + to.getCol()) / 2);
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