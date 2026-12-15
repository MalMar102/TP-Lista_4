package com.checkers.api;

/**
 * Outcome of a move attempt. Lets clients tell the player why a move was rejected.
 */
public enum MoveResult {
    OK,
    NOT_YOUR_TURN,
    INVALID_MOVE,
    GAME_OVER
}