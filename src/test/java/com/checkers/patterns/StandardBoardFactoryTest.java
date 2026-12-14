package com.checkers.patterns;

import com.checkers.model.Board;
import com.checkers.model.Field;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StandardBoardFactoryTest {
    private final Board board = new StandardBoardFactory().createBoard();

    @Test
    void eachPlayerHasTwelvePieces() {
        assertEquals(12, board.countPieces(PieceColor.WHITE));
        assertEquals(12, board.countPieces(PieceColor.BLACK));
    }

    @Test
    void piecesStandOnlyOnDarkFields() {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Field field = board.getField(new Position(row, col));
                if (!field.isEmpty()) {
                    assertTrue(field.isDark(), "Piece on light field " + field.getPosition());
                }
            }
        }
    }

    @Test
    void whiteStartsOnLowRowsAndBlackOnHighRows() {
        assertEquals(PieceColor.WHITE, board.getField(Position.fromNotation("A1")).getPiece().getColor());
        assertEquals(PieceColor.WHITE, board.getField(Position.fromNotation("C3")).getPiece().getColor());
        assertEquals(PieceColor.BLACK, board.getField(Position.fromNotation("B6")).getPiece().getColor());
        assertEquals(PieceColor.BLACK, board.getField(Position.fromNotation("H8")).getPiece().getColor());
    }

    @Test
    void middleRowsAreEmpty() {
        for (int row = 3; row <= 4; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                assertTrue(board.getField(new Position(row, col)).isEmpty());
            }
        }
    }
}