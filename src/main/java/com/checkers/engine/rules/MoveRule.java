package com.checkers.engine.rules;

import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/**
 * Strategy pattern: one small, independent rule about a move.
 */
public interface MoveRule {
    boolean allows(Board board, PieceColor player, Move move);
}