package com.checkers.engine.rules;

import com.checkers.model.Board;
import com.checkers.model.Field;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/** The target field must exist, be dark and be empty. */
public class TargetEmptyDarkRule implements MoveRule {
    @Override
    public boolean allows(Board board, PieceColor player, Move move) {
        Field to = board.getField(move.getTo());
        return to != null && to.isDark() && to.isEmpty();
    }
}