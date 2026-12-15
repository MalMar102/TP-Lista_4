package com.checkers.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PieceColorTest {
    @Test
    void oppositeSwapsColors() {
        assertEquals(PieceColor.BLACK, PieceColor.WHITE.opposite());
        assertEquals(PieceColor.WHITE, PieceColor.BLACK.opposite());
    }

    @Test
    void whiteMovesUpAndBlackMovesDown() {
        assertEquals(1, PieceColor.WHITE.getForwardDirection());
        assertEquals(-1, PieceColor.BLACK.getForwardDirection());
    }
}