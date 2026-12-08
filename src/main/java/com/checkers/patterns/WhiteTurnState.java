package com.checkers.patterns;

import com.checkers.model.PieceColor;

/**
 * Represents the state when it is the white player's turn.
 */
public class WhiteTurnState implements TurnState {
    @Override
    public PieceColor getCurrentPlayer() {
        return PieceColor.WHITE;
    }

    @Override
    public TurnState nextTurn() {
        return new BlackTurnState();
    }
}