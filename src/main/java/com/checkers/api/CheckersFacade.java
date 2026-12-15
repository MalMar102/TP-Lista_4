package com.checkers.api;

import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/**
 * Facade pattern: provides a simplified interface for the network server to control the game.
 */
public interface CheckersFacade {
    MoveResult makeMove(PieceColor player, Move move);
    PieceColor getCurrentTurn();
    String renderBoard();
    boolean isGameOver();
    PieceColor getWinner();
}