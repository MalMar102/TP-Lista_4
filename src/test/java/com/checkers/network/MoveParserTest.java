package com.checkers.network;

import com.checkers.model.Move;
import com.checkers.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoveParserTest {

    @Test
    void parsesStandardMove() {
        Move move = MoveParser.parse("A3-B4");

        assertEquals(new Move(new Position(2, 0), new Position(3, 1)), move);
    }

    @Test
    void parsesLowerCaseMove() {
        assertEquals(MoveParser.parse("A3-B4"), MoveParser.parse("a3-b4"));
    }

    @Test
    void ignoresSurroundingWhitespace() {
        assertEquals(MoveParser.parse("A3-B4"), MoveParser.parse("  A3 - B4  "));
    }

    @Test
    void parsesMoveAcrossWholeBoard() {
        Move move = MoveParser.parse("H8-A1");

        assertEquals(new Move(new Position(7, 7), new Position(0, 0)), move);
    }

    @Test
    void formatsMoveBackToNotation() {
        assertEquals("A3-B4", MoveParser.format(new Move(new Position(2, 0), new Position(3, 1))));
    }

    @Test
    void formatAndParseAreInverse() {
        Move move = new Move(new Position(5, 2), new Position(4, 3));

        assertEquals(move, MoveParser.parse(MoveParser.format(move)));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "   ",
            "A3",
            "A3B4",
            "A3-",
            "-B4",
            "A3--B4",
            "A3-B4-C5",
            "A3 B4",
            "A3:B4",
            "A9-B4",
            "A0-B4",
            "I1-B4",
            "A3-J4",
            "33-B4",
            "AA-B4",
            "A33-B4",
            "hello"
    })
    void rejectsMalformedMoves(String text) {
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(text));
    }
}
