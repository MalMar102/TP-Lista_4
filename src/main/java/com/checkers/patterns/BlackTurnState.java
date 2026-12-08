package com.checkers.patterns;

import com.checkers.model.PieceColor;

/**
 * Represents the state when it is the black player's turn.
 */
public class BlackTurnState implements TurnState {
    @Override
    public PieceColor getCurrentPlayer() {
        return PieceColor.BLACK;
    }

    @Override
    public TurnState nextTurn() {
        return new WhiteTurnState();
    }
}