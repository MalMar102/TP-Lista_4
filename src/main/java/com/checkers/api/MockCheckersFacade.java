package com.checkers.api;

import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/**
 * Stub implementation of CheckersFacade used to test networking before the engine is ready.
 */
public class MockCheckersFacade implements CheckersFacade {
    private PieceColor currentTurn = PieceColor.WHITE;

    @Override
    public boolean makeMove(PieceColor player, Move move) {
        if (player != currentTurn) {
            return false;
        }
        currentTurn = (currentTurn == PieceColor.WHITE) ? PieceColor.BLACK : PieceColor.WHITE;
        return true;
    }

    @Override
    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    @Override
    public String renderBoard() {
        return "[MOCK BOARD]";
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public PieceColor getWinner() {
        return null;
    }
}