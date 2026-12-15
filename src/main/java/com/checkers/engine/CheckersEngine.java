package com.checkers.engine;

import com.checkers.api.CheckersFacade;
import com.checkers.api.MoveResult;
import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;
import com.checkers.patterns.BoardFactory;
import com.checkers.patterns.TurnState;

/**
 * Coordinates the board, turn states, and rule validators.
 */
public class CheckersEngine implements CheckersFacade {
    private Board board;
    private TurnState turnState;
    private MoveValidator moveValidator;
    private BoardRenderer boardRenderer;
    private GameStatusChecker statusChecker;

    public CheckersEngine(BoardFactory boardFactory) {
        // TODO: initialize fields and create board using boardFactory
    }

    @Override
    public MoveResult makeMove(PieceColor player, Move move) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public PieceColor getCurrentTurn() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public String renderBoard() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public boolean isGameOver() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public PieceColor getWinner() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}