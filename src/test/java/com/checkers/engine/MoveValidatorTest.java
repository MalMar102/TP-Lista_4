package com.checkers.engine;

import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.Piece;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {
    private final MoveValidator validator = new MoveValidator();
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    private void place(String field, PieceColor color) {
        board.getField(Position.fromNotation(field)).setPiece(new Piece(color));
    }

    private static Move move(String from, String to) {
        return new Move(Position.fromNotation(from), Position.fromNotation(to));
    }

    private boolean valid(PieceColor player, String from, String to) {
        return validator.isValidMove(board, player, move(from, to));
    }

    // --- ordinary step ---

    @Test
    void whiteMovesOneSquareForward() {
        place("A3", PieceColor.WHITE);
        assertTrue(valid(PieceColor.WHITE, "A3", "B4"));
    }

    @Test
    void blackMovesOneSquareForwardWhichIsDown() {
        place("B6", PieceColor.BLACK);
        assertTrue(valid(PieceColor.BLACK, "B6", "A5"));
    }

    @Test
    void ordinaryPieceCannotStepBackward() {
        place("B4", PieceColor.WHITE);
        assertFalse(valid(PieceColor.WHITE, "B4", "A3"));
    }

    @Test
    void cannotMoveStraight() {
        place("A3", PieceColor.WHITE);
        assertFalse(valid(PieceColor.WHITE, "A3", "A4"));
    }

    @Test
    void cannotMoveTwoSquaresWithoutCapture() {
        place("A3", PieceColor.WHITE);
        assertFalse(valid(PieceColor.WHITE, "A3", "C5"));
    }

    // --- basic rules ---

    @Test
    void cannotMoveFromEmptyField() {
        assertFalse(valid(PieceColor.WHITE, "A3", "B4"));
    }

    @Test
    void cannotMoveOpponentsPiece() {
        place("A3", PieceColor.WHITE);
        assertFalse(valid(PieceColor.BLACK, "A3", "B2"));
    }

    @Test
    void cannotMoveOntoOccupiedField() {
        place("A3", PieceColor.WHITE);
        place("B4", PieceColor.BLACK);
        assertFalse(valid(PieceColor.WHITE, "A3", "B4"));
    }

    @Test
    void cannotMoveOutsideTheBoard() {
        place("H7", PieceColor.WHITE);
        Move offBoard = new Move(Position.fromNotation("H7"), new Position(7, 8));
        assertFalse(validator.isValidMove(board, PieceColor.WHITE, offBoard));
    }

    @Test
    void nullMoveIsInvalid() {
        assertFalse(validator.isValidMove(board, PieceColor.WHITE, null));
    }

    // --- single capture ---

    @Test
    void captureForwardOverOpponent() {
        place("A3", PieceColor.WHITE);
        place("B4", PieceColor.BLACK);
        assertTrue(valid(PieceColor.WHITE, "A3", "C5"));
    }

    @Test
    void captureBackwardOverOpponent() {
        place("C5", PieceColor.WHITE);
        place("B4", PieceColor.BLACK);
        assertTrue(valid(PieceColor.WHITE, "C5", "A3"));
    }

    @Test
    void cannotJumpOverEmptyField() {
        place("A3", PieceColor.WHITE);
        assertFalse(valid(PieceColor.WHITE, "A3", "C5"));
    }

    @Test
    void cannotJumpOverOwnPiece() {
        place("A3", PieceColor.WHITE);
        place("B4", PieceColor.WHITE);
        assertFalse(valid(PieceColor.WHITE, "A3", "C5"));
    }

    @Test
    void cannotLandOnOccupiedField() {
        place("A3", PieceColor.WHITE);
        place("B4", PieceColor.BLACK);
        place("C5", PieceColor.BLACK);
        assertFalse(valid(PieceColor.WHITE, "A3", "C5"));
    }

    @Test
    void isCaptureMoveDetectsJumps() {
        assertTrue(validator.isCaptureMove(move("A3", "C5")));
        assertFalse(validator.isCaptureMove(move("A3", "B4")));
    }
}