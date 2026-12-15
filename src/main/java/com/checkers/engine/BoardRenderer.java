package com.checkers.engine;

import com.checkers.model.Board;
import com.checkers.model.Field;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;

/**
 * Formats the board state into a readable ASCII representation.
 * Row 8 is printed at the top, so white (rows 1-3) is at the bottom.
 * Symbols: w = white piece, b = black piece, . = empty dark field, - = light field.
 */
public class BoardRenderer {
    public String render(Board board) {
        StringBuilder sb = new StringBuilder("  A B C D E F G H\n");
        for (int row = Board.SIZE - 1; row >= 0; row--) {
            sb.append(row + 1);
            for (int col = 0; col < Board.SIZE; col++) {
                sb.append(' ').append(symbolOf(board.getField(new Position(row, col))));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private char symbolOf(Field field) {
        if (!field.isDark()) {
            return '-';
        }
        if (field.isEmpty()) {
            return '.';
        }
        return field.getPiece().getColor() == PieceColor.WHITE ? 'w' : 'b';
    }
}