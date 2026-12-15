package com.checkers.server;

import com.checkers.api.CheckersFacade;
import com.checkers.api.MoveResult;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;
import com.checkers.network.MoveParser;
import com.checkers.network.Protocol;

import java.util.EnumMap;
import java.util.Map;

public class GameSession {
    private final CheckersFacade facade;
    private final Map<PieceColor, GameObserver> players = new EnumMap<>(PieceColor.class);
    private boolean closed;

    public GameSession(CheckersFacade facade) {
        this.facade = facade;
    }

    public synchronized PieceColor join(GameObserver observer) {
        if (closed) {
            return null;
        }
        PieceColor color;
        if (!players.containsKey(PieceColor.WHITE)) {
            color = PieceColor.WHITE;
        } else if (!players.containsKey(PieceColor.BLACK)) {
            color = PieceColor.BLACK;
        } else {
            return null;
        }
        players.put(color, observer);
        observer.update(Protocol.message(Protocol.ROLE, color.name()));
        if (players.size() == 2) {
            broadcast(Protocol.START);
            broadcastBoardAndTurn();
        } else {
            observer.update(Protocol.WAIT);
        }
        return color;
    }

    public synchronized void handleLine(PieceColor player, String line) {
        GameObserver sender = players.get(player);
        if (sender == null || closed) {
            return;
        }
        if (!Protocol.MOVE.equals(Protocol.command(line))) {
            sender.update(rejected(Protocol.UNKNOWN_COMMAND));
            return;
        }
        if (players.size() < 2) {
            sender.update(rejected(Protocol.WAITING_FOR_OPPONENT));
            return;
        }
        Move move;
        try {
            move = MoveParser.parse(Protocol.argument(line));
        } catch (IllegalArgumentException e) {
            sender.update(rejected(Protocol.BAD_FORMAT));
            return;
        }
        MoveResult result = facade.makeMove(player, move);
        if (result != MoveResult.OK) {
            sender.update(rejected(result.name()));
            return;
        }
        broadcast(Protocol.message(Protocol.MOVED, player.name() + " " + MoveParser.format(move)));
        if (facade.isGameOver()) {
            PieceColor winner = facade.getWinner();
            broadcast(boardMessage());
            broadcast(Protocol.message(Protocol.GAME_OVER, winner == null ? Protocol.NO_WINNER : winner.name()));
        } else {
            broadcastBoardAndTurn();
        }
    }

    public synchronized void leave(PieceColor player) {
        if (players.remove(player) == null) {
            return;
        }
        closed = true;
        broadcast(Protocol.OPPONENT_LEFT);
    }

    public synchronized boolean isFull() {
        return players.size() == 2;
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    private void broadcastBoardAndTurn() {
        broadcast(boardMessage());
        broadcast(Protocol.message(Protocol.TURN, facade.getCurrentTurn().name()));
    }

    private String boardMessage() {
        return Protocol.message(Protocol.BOARD, Protocol.escape(facade.renderBoard()));
    }

    private String rejected(String reason) {
        return Protocol.message(Protocol.REJECTED, reason);
    }

    private void broadcast(String message) {
        for (GameObserver observer : players.values()) {
            observer.update(message);
        }
    }
}
