package com.checkers.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ProtocolTest {

    @Test
    void buildsMessageWithArgument() {
        assertEquals("MOVE A3-B4", Protocol.message(Protocol.MOVE, "A3-B4"));
    }

    @Test
    void buildsMessageWithoutArgument() {
        assertEquals("WAIT", Protocol.message(Protocol.WAIT, ""));
        assertEquals("WAIT", Protocol.message(Protocol.WAIT, null));
    }

    @Test
    void extractsCommandAndArgument() {
        assertEquals("MOVE", Protocol.command("MOVE A3-B4"));
        assertEquals("A3-B4", Protocol.argument("MOVE A3-B4"));
    }

    @Test
    void lineWithoutArgumentHasEmptyArgument() {
        assertEquals("WAIT", Protocol.command("WAIT"));
        assertEquals("", Protocol.argument("WAIT"));
    }

    @Test
    void argumentKeepsLaterSpaces() {
        assertEquals("WHITE A3-B4", Protocol.argument("MOVED WHITE A3-B4"));
    }

    @Test
    void argumentKeepsLeadingSpaces() {
        assertEquals("  A B C", Protocol.argument("BOARD   A B C"));
    }

    @Test
    void nullAndEmptyLinesHaveNoCommand() {
        assertEquals("", Protocol.command(null));
        assertEquals("", Protocol.argument(null));
        assertEquals("", Protocol.command(""));
        assertEquals("", Protocol.argument(""));
    }

    @Test
    void escapeRemovesLineBreaks() {
        String escaped = Protocol.escape("row1\nrow2\r\nrow3");

        assertFalse(escaped.contains("\n"));
        assertFalse(escaped.contains("\r"));
        assertEquals("row1\\nrow2\\nrow3", escaped);
    }

    @Test
    void escapeAndUnescapeRoundTripMultilineText() {
        String board = "  A B C\n1 . x .\n2 o . o\n";

        assertEquals(board, Protocol.unescape(Protocol.escape(board)));
    }

    @Test
    void escapeAndUnescapeRoundTripBackslashes() {
        String text = "a\\nb\\\\c\nd";

        assertEquals(text, Protocol.unescape(Protocol.escape(text)));
    }

    @Test
    void boardMessageSurvivesTransport() {
        String board = " A B\n1 . x\n";
        String line = Protocol.message(Protocol.BOARD, Protocol.escape(board));

        assertEquals(Protocol.BOARD, Protocol.command(line));
        assertEquals(board, Protocol.unescape(Protocol.argument(line)));
    }
}
