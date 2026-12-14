package com.checkers.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    void newBoardIsEmptyWithAlternatingColors() {
        assertEquals(0, board.countPieces(PieceColor.WHITE));
        assertEquals(0, board.countPieces(PieceColor.BLACK));
        assertTrue(board.getField(new Position(0, 0)).isDark());
        assertFalse(board.getField(new Position(0, 1)).isDark());
    }

    @Test
    void getFieldOutsideBoardReturnsNull() {
        assertNull(board.getField(new Position(8, 0)));
        assertNull(board.getField(null));
    }

    @Test
    void movePieceTransfersPiece() {
        Position from = new Position(2, 0);
        Position to = new Position(3, 1);
        board.getField(from).setPiece(new Piece(PieceColor.WHITE));

        board.movePiece(new Move(from, to));

        assertTrue(board.getField(from).isEmpty());
        assertEquals(PieceColor.WHITE, board.getField(to).getPiece().getColor());
    }

    @Test
    void movePieceFromEmptyFieldThrows() {
        Move move = new Move(new Position(2, 0), new Position(3, 1));
        assertThrows(IllegalArgumentException.class, () -> board.movePiece(move));
    }

    @Test
    void movePieceToOccupiedFieldThrows() {
        Position from = new Position(2, 0);
        Position to = new Position(3, 1);
        board.getField(from).setPiece(new Piece(PieceColor.WHITE));
        board.getField(to).setPiece(new Piece(PieceColor.BLACK));
        assertThrows(IllegalArgumentException.class, () -> board.movePiece(new Move(from, to)));
    }

    @Test
    void removePieceClearsField() {
        Position pos = new Position(4, 2);
        board.getField(pos).setPiece(new Piece(PieceColor.BLACK));

        board.removePiece(pos);

        assertTrue(board.getField(pos).isEmpty());
    }

    @Test
    void countPiecesCountsPerColor() {
        board.getField(new Position(0, 0)).setPiece(new Piece(PieceColor.WHITE));
        board.getField(new Position(0, 2)).setPiece(new Piece(PieceColor.WHITE));
        board.getField(new Position(7, 1)).setPiece(new Piece(PieceColor.BLACK));
        assertEquals(2, board.countPieces(PieceColor.WHITE));
        assertEquals(1, board.countPieces(PieceColor.BLACK));
    }
}