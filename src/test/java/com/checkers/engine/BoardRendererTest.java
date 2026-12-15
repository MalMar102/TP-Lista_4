package com.checkers.engine;

import com.checkers.patterns.StandardBoardFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardRendererTest {
    private final String[] lines = new BoardRenderer()
            .render(new StandardBoardFactory().createBoard()).split("\n");

    @Test
    void hasHeaderAndEightRows() {
        assertEquals(9, lines.length);
        assertEquals("  A B C D E F G H", lines[0]);
    }

    @Test
    void whiteIsAtTheBottom() {
        assertEquals("1 w - w - w - w -", lines[8]);
    }

    @Test
    void blackIsAtTheTop() {
        assertEquals("8 - b - b - b - b", lines[1]);
    }

    @Test
    void middleRowsAreEmpty() {
        assertEquals("4 - . - . - . - .", lines[5]);
        assertEquals("5 . - . - . - . -", lines[4]);
    }

    @Test
    void containsTwelvePiecesOfEachColor() {
        String text = String.join("\n", lines);
        assertEquals(12L, text.chars().filter(c -> c == 'w').count());
        assertEquals(12L, text.chars().filter(c -> c == 'b').count());
    }
}