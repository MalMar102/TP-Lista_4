package com.checkers.engine.rules;

import com.checkers.model.Board;
import com.checkers.model.Field;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/** Single capture: jump diagonally (forward or backward) over an opponent piece (rule 4). */
public class SingleCaptureRule implements MoveRule {
    @Override
    public boolean allows(Board board, PieceColor player, Move move) {
        if (!move.isJump()) {
            return false;
        }
        Field jumped = board.getField(move.getJumpedPosition());
        return jumped != null && !jumped.isEmpty()
                && jumped.getPiece().getColor() == player.opposite();
    }
}