package com.checkers.client;

import com.checkers.model.Move;
import com.checkers.network.MoveParser;
import com.checkers.network.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class ConsoleUI {
    private final BufferedReader input;
    private final PrintStream output;
    private volatile boolean finished;

    public ConsoleUI(InputStream in, PrintStream out) {
        this.input = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.output = out;
    }

    public void run(Consumer<Move> moveSender) throws IOException {
        output.println("Enter moves like A3-B4. Type 'quit' to exit.");
        String line;
        while (!finished && (line = input.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
                return;
            }
            try {
                moveSender.accept(MoveParser.parse(line));
            } catch (IllegalArgumentException e) {
                output.println("Invalid move. Use a format like A3-B4.");
            }
        }
    }

    public void onServerMessage(String line) {
        String argument = Protocol.argument(line);
        switch (Protocol.command(line)) {
            case Protocol.ROLE -> output.println("You play " + argument + ".");
            case Protocol.WAIT -> output.println("Waiting for an opponent...");
            case Protocol.START -> output.println("Game started.");
            case Protocol.BOARD -> output.println(Protocol.unescape(argument));
            case Protocol.TURN -> output.println("Turn: " + argument);
            case Protocol.MOVED -> output.println("Move played: " + argument);
            case Protocol.REJECTED -> output.println(describeRejection(argument));
            case Protocol.GAME_OVER -> {
                output.println(Protocol.NO_WINNER.equals(argument)
                        ? "Game over. No winner."
                        : "Game over. Winner: " + argument);
                finished = true;
            }
            case Protocol.OPPONENT_LEFT -> {
                output.println("Your opponent left the game.");
                finished = true;
            }
            case Protocol.DISCONNECTED -> {
                output.println("Disconnected from the server.");
                finished = true;
            }
            default -> {
            }
        }
    }

    private String describeRejection(String reason) {
        return switch (reason) {
            case "NOT_YOUR_TURN" -> "Not your turn.";
            case "INVALID_MOVE" -> "Illegal move.";
            case "GAME_OVER" -> "The game is over.";
            case Protocol.BAD_FORMAT -> "Invalid move format. Use e.g. A3-B4.";
            case Protocol.UNKNOWN_COMMAND -> "Unknown command.";
            case Protocol.WAITING_FOR_OPPONENT -> "Waiting for the opponent to join.";
            case Protocol.SESSION_UNAVAILABLE -> "Game unavailable, try again.";
            default -> "Move rejected: " + reason;
        };
    }
}
