package com.checkers.engine;

import com.checkers.api.MoveResult;
import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.Piece;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;
import com.checkers.patterns.BoardFactory;
import com.checkers.patterns.StandardBoardFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CheckersEngineTest {
    private static Move move(String from, String to) {
        return new Move(Position.fromNotation(from), Position.fromNotation(to));
    }

    /** Engine on a custom position, e.g. engineWith("A3", "B4,H8"). Uses Factory Method. */
    private static CheckersEngine engineWith(String whites, String blacks) {
        Board board = new Board();
        for (String field : whites.split(",")) {
            board.getField(Position.fromNotation(field)).setPiece(new Piece(PieceColor.WHITE));
        }
        for (String field : blacks.split(",")) {
            board.getField(Position.fromNotation(field)).setPiece(new Piece(PieceColor.BLACK));
        }
        return new CheckersEngine(new BoardFactory() {
            @Override
            public Board createBoard() {
                return board;
            }
        });
    }

    private static long count(String text, char symbol) {
        return text.chars().filter(c -> c == symbol).count();
    }

    @Test
    void whiteStartsAndGameIsRunning() {
        CheckersEngine engine = new CheckersEngine(new StandardBoardFactory());
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
        assertFalse(engine.isGameOver());
        assertNull(engine.getWinner());
    }

    @Test
    void blackCannotMoveFirst() {
        CheckersEngine engine = new CheckersEngine(new StandardBoardFactory());
        assertEquals(MoveResult.NOT_YOUR_TURN, engine.makeMove(PieceColor.BLACK, move("B6", "A5")));
    }

    @Test
    void validMoveSwitchesTurns() {
        CheckersEngine engine = new CheckersEngine(new StandardBoardFactory());
        assertEquals(MoveResult.OK, engine.makeMove(PieceColor.WHITE, move("A3", "B4")));
        assertEquals(PieceColor.BLACK, engine.getCurrentTurn());
        assertEquals(MoveResult.OK, engine.makeMove(PieceColor.BLACK, move("B6", "A5")));
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
    }

    @Test
    void invalidMoveIsRejectedAndKeepsTurn() {
        CheckersEngine engine = new CheckersEngine(new StandardBoardFactory());
        assertEquals(MoveResult.INVALID_MOVE, engine.makeMove(PieceColor.WHITE, move("A1", "B2")));
        assertEquals(PieceColor.WHITE, engine.getCurrentTurn());
    }

    @Test
    void captureRemovesJumpedPiece() {
        CheckersEngine engine = engineWith("A3", "B4,H8");
        assertEquals(MoveResult.OK, engine.makeMove(PieceColor.WHITE, move("A3", "C5")));
        String board = engine.renderBoard();
        assertEquals(1L, count(board, 'b'));
        assertEquals(1L, count(board, 'w'));
    }

    @Test
    void captureBackwardWorks() {
        CheckersEngine engine = engineWith("C5", "B4,H8");
        assertEquals(MoveResult.OK, engine.makeMove(PieceColor.WHITE, move("C5", "A3")));
        assertEquals(1L, count(engine.renderBoard(), 'b'));
    }

    @Test
    void jumpWithoutOpponentIsInvalid() {
        CheckersEngine engine = engineWith("A3", "H8");
        assertEquals(MoveResult.INVALID_MOVE, engine.makeMove(PieceColor.WHITE, move("A3", "C5")));
    }

    @Test
    void capturingLastPieceEndsTheGame() {
        CheckersEngine engine = engineWith("A3", "B4");
        engine.makeMove(PieceColor.WHITE, move("A3", "C5"));
        assertTrue(engine.isGameOver());
        assertEquals(PieceColor.WHITE, engine.getWinner());
    }

    @Test
    void noMovesAfterGameOver() {
        CheckersEngine engine = engineWith("A3", "B4");
        engine.makeMove(PieceColor.WHITE, move("A3", "C5"));
        assertEquals(MoveResult.GAME_OVER, engine.makeMove(PieceColor.BLACK, move("B6", "A5")));
    }
}