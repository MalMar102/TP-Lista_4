package com.checkers.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PositionTest {
    @Test
    void equalCoordinatesAreEqual() {
        assertEquals(new Position(2, 3), new Position(2, 3));
        assertEquals(new Position(2, 3).hashCode(), new Position(2, 3).hashCode());
        assertNotEquals(new Position(2, 3), new Position(3, 2));
    }

    @Test
    void validityDependsOnBoardSize() {
        assertTrue(new Position(0, 7).isValid(8));
        assertFalse(new Position(-1, 0).isValid(8));
        assertFalse(new Position(0, 8).isValid(8));
    }

    @Test
    void toStringUsesCheckersNotation() {
        assertEquals("A1", new Position(0, 0).toString());
        assertEquals("B4", new Position(3, 1).toString());
        assertEquals("H8", new Position(7, 7).toString());
    }

    @Test
    void fromNotationParsesBothCases() {
        assertEquals(new Position(2, 0), Position.fromNotation("A3"));
        assertEquals(new Position(3, 1), Position.fromNotation("b4"));
    }

    @Test
    void fromNotationRejectsGarbage() {
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("I1"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("A9"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation("A"));
        assertThrows(IllegalArgumentException.class, () -> Position.fromNotation(null));
    }
}