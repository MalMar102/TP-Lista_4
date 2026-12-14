package com.checkers.model;

/**
 * Stores the 8x8 grid of fields and performs basic piece placement changes.
 */
public class Board {
    public static final int SIZE = 8;
    private final Field[][] fields = new Field[SIZE][SIZE];

    /** Creates an empty board: every field exists, dark fields where (row + col) is even. */
    public Board() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                fields[row][col] = new Field(new Position(row, col), isDarkSquare(row, col));
            }
        }
    }

    /** Single source of truth for the colouring convention: A1 (0,0) is dark. */
    public static boolean isDarkSquare(int row, int col) {
        return (row + col) % 2 == 0;
    }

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

    /** Moves a piece from move.from to move.to. Does not validate rules - that is MoveValidator's job. */
    public void movePiece(Move move) {
        Field from = getField(move.getFrom());
        Field to = getField(move.getTo());
        if (from == null || to == null) {
            throw new IllegalArgumentException("Move outside the board");
        }
        if (from.isEmpty()) {
            throw new IllegalArgumentException("No piece at " + move.getFrom());
        }
        if (!to.isEmpty()) {
            throw new IllegalArgumentException("Target field occupied: " + move.getTo());
        }
        to.setPiece(from.getPiece());
        from.setPiece(null);
    }

    public void removePiece(Position position) {
        Field field = getField(position);
        if (field == null) {
            throw new IllegalArgumentException("Position outside the board");
        }
        field.setPiece(null);
    }

    /** Counts pieces of the given color (used later by GameStatusChecker). */
    public int countPieces(PieceColor color) {
        int count = 0;
        for (Field[] row : fields) {
            for (Field field : row) {
                if (!field.isEmpty() && field.getPiece().getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
}