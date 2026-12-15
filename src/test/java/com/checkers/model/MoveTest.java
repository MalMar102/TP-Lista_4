package com.checkers.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MoveTest {
    private static Move move(String from, String to) {
        return new Move(Position.fromNotation(from), Position.fromNotation(to));
    }

    @Test
    void toStringUsesDashNotation() {
        assertEquals("A3-B4", move("A3", "B4").toString());
    }

    @Test
    void equalMovesAreEqual() {
        Move a = new Move(new Position(2, 0), new Position(3, 1));
        Move b = new Move(new Position(2, 0), new Position(3, 1));
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differenceHelpersWork() {
        Move m = new Move(new Position(2, 0), new Position(4, 2));
        assertEquals(2, m.getRowDifference());
        assertEquals(2, m.getColDifference());
    }

    @Test
    void jumpIsTwoSquareDiagonal() {
        assertTrue(move("A3", "C5").isJump());
        assertTrue(move("C5", "A3").isJump());
        assertFalse(move("A3", "B4").isJump());
        assertFalse(move("A3", "A5").isJump());
    }

    @Test
    void jumpedPositionIsMiddleSquare() {
        assertEquals(Position.fromNotation("B4"), move("A3", "C5").getJumpedPosition());
        assertEquals(Position.fromNotation("B4"), move("C5", "A3").getJumpedPosition());
    }

    @Test
    void jumpedPositionOfNormalMoveThrows() {
        assertThrows(IllegalStateException.class, () -> move("A3", "B4").getJumpedPosition());
    }
}