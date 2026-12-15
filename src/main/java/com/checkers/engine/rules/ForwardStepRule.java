package com.checkers.engine.rules;

import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/** Ordinary piece: one square diagonally forward (rule 3). */
public class ForwardStepRule implements MoveRule {
    @Override
    public boolean allows(Board board, PieceColor player, Move move) {
        return move.getRowDifference() == player.getForwardDirection()
                && Math.abs(move.getColDifference()) == 1;
    }
}