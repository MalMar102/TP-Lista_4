package com.checkers.patterns;

import com.checkers.model.Board;

/**
 * Factory Method pattern: abstract creator for initializing game boards.
 */
public abstract class BoardFactory {
    public abstract Board createBoard();
}