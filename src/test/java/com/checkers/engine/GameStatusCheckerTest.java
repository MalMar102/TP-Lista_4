package com.checkers.engine;

import com.checkers.model.Board;
import com.checkers.model.Piece;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;
import com.checkers.patterns.StandardBoardFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameStatusCheckerTest {
    private final GameStatusChecker checker = new GameStatusChecker();

    @Test
    void gameRunsAtStart() {
        Board board = new StandardBoardFactory().createBoard();
        assertFalse(checker.isGameOver(board));
        assertNull(checker.getWinner(board));
    }

    @Test
    void whiteWinsWhenBlackHasNoPieces() {
        Board board = new Board();
        board.getField(Position.fromNotation("A3")).setPiece(new Piece(PieceColor.WHITE));
        assertTrue(checker.isGameOver(board));
        assertEquals(PieceColor.WHITE, checker.getWinner(board));
    }

    @Test
    void blackWinsWhenWhiteHasNoPieces() {
        Board board = new Board();
        board.getField(Position.fromNotation("B6")).setPiece(new Piece(PieceColor.BLACK));
        assertTrue(checker.isGameOver(board));
        assertEquals(PieceColor.BLACK, checker.getWinner(board));
    }
}