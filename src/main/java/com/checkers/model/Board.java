package com.checkers.model;

/**
 * Stores the 8x8 grid of fields and performs basic piece placement changes.
 */
public class Board {
    public static final int SIZE = 8;
    private final Field[][] fields = new Field[SIZE][SIZE];

    public Field getField(Position position) {
        if (position == null || !position.isValid(SIZE)) {
            return null;
        }
        return fields[position.getRow()][position.getCol()];
    }

    public void setField(Field field) {
        Position pos = field.getPosition();
        fields[pos.getRow()][pos.getCol()] = field;
    }

    public void movePiece(Move move) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void removePiece(Position position) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}