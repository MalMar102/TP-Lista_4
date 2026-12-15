package com.checkers.engine.rules;

import com.checkers.model.Board;
import com.checkers.model.Field;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;

/** The starting field must hold a piece of the moving player. */
public class OwnPieceRule implements MoveRule {
    @Override
    public boolean allows(Board board, PieceColor player, Move move) {
        Field from = board.getField(move.getFrom());
        return from != null && !from.isEmpty() && from.getPiece().getColor() == player;
    }
}