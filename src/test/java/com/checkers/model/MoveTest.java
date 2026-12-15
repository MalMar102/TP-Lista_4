package com.checkers.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MoveTest {
    @Test
    void toStringUsesDashNotation() {
        assertEquals("A3-B4", new Move(Position.fromNotation("A3"), Position.fromNotation("B4")).toString());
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
}