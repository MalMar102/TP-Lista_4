package com.checkers.client;

import com.checkers.model.Move;
import com.checkers.model.Position;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleUITest {
    private final ByteArrayOutputStream captured = new ByteArrayOutputStream();

    private ConsoleUI uiWithInput(String input) {
        return new ConsoleUI(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    @Test
    void validInputIsSentAsMove() throws IOException {
        List<Move> sent = new ArrayList<>();

        uiWithInput("A3-B4\nquit\n").run(sent::add);

        assertEquals(List.of(new Move(new Position(2, 0), new Position(3, 1))), sent);
    }

    @Test
    void invalidInputIsReportedAndNotSent() throws IOException {
        List<Move> sent = new ArrayList<>();

        uiWithInput("nonsense\nquit\n").run(sent::add);

        assertTrue(sent.isEmpty());
        assertTrue(output().contains("Invalid move"));
    }

    @Test
    void blankLinesAreIgnored() throws IOException {
        List<Move> sent = new ArrayList<>();

        uiWithInput("\n   \nA3-B4\nquit\n").run(sent::add);

        assertEquals(1, sent.size());
    }

    @Test
    void quitStopsReadingInput() throws IOException {
        List<Move> sent = new ArrayList<>();

        uiWithInput("quit\nA3-B4\n").run(sent::add);

        assertTrue(sent.isEmpty());
    }

    @Test
    void endOfInputStopsTheLoop() throws IOException {
        uiWithInput("").run(move -> {
        });
    }

    @Test
    void gameOverStopsTheLoop() throws IOException {
        List<Move> sent = new ArrayList<>();
        ConsoleUI ui = uiWithInput("A3-B4\n");

        ui.onServerMessage("GAMEOVER WHITE");
        ui.run(sent::add);

        assertTrue(sent.isEmpty());
        assertTrue(output().contains("Winner: WHITE"));
    }

    @Test
    void roleIsAnnounced() {
        uiWithInput("").onServerMessage("ROLE BLACK");

        assertTrue(output().contains("You play BLACK"));
    }

    @Test
    void boardIsPrintedAsMultipleLines() {
        uiWithInput("").onServerMessage("BOARD row1\\nrow2");

        assertTrue(output().contains("row1\nrow2"));
    }

    @Test
    void rejectionReasonsAreDescribed() {
        ConsoleUI ui = uiWithInput("");

        ui.onServerMessage("REJECTED NOT_YOUR_TURN");
        ui.onServerMessage("REJECTED INVALID_MOVE");

        assertTrue(output().contains("Not your turn."));
        assertTrue(output().contains("Illegal move."));
    }

    @Test
    void disconnectIsAnnounced() {
        uiWithInput("").onServerMessage("DISCONNECTED");

        assertTrue(output().contains("Disconnected"));
    }

    @Test
    void unknownServerMessagesAreIgnored() {
        uiWithInput("").onServerMessage("SOMETHING_NEW data");

        assertEquals("", output());
    }
}
