package com.checkers.patterns;

import com.checkers.model.PieceColor;

/**
 * State pattern: defines behavior for the active player's turn.
 */
public interface TurnState {
    PieceColor getCurrentPlayer();
    TurnState nextTurn();
}