package com.checkers.patterns;

import com.checkers.model.Board;
import com.checkers.model.Piece;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;

/**
 * Creates a standard 8x8 board with 12 white and 12 black pieces on dark fields.
 * White occupies rows 0-2, black occupies rows 5-7.
 */
public class StandardBoardFactory extends BoardFactory {
    private static final int ROWS_PER_PLAYER = 3;

    @Override
    public Board createBoard() {
        Board board = new Board();
        for (int row = 0; row < ROWS_PER_PLAYER; row++) {
            placeRow(board, row, PieceColor.WHITE);
        }
        for (int row = Board.SIZE - ROWS_PER_PLAYER; row < Board.SIZE; row++) {
            placeRow(board, row, PieceColor.BLACK);
        }
        return board;
    }

    private void placeRow(Board board, int row, PieceColor color) {
        for (int col = 0; col < Board.SIZE; col++) {
            if (Board.isDarkSquare(row, col)) {
                board.getField(new Position(row, col)).setPiece(new Piece(color));
            }
        }
    }
}