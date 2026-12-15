package com.checkers.engine;

import com.checkers.model.Board;
import com.checkers.model.PieceColor;

/**
 * Checks win conditions and counts remaining pieces on the board.
 * Iteration 1: a player loses when they have no pieces left.
 */
public class GameStatusChecker {
    public boolean isGameOver(Board board) {
        return getWinner(board) != null;
    }

    /** Returns the winner, or null while the game is still running. */
    public PieceColor getWinner(Board board) {
        for (PieceColor color : PieceColor.values()) {
            if (board.countPieces(color) == 0) {
                return color.opposite();
            }
        }
        return null;
    }
}