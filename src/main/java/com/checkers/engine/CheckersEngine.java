package com.checkers.engine;

import com.checkers.api.CheckersFacade;
import com.checkers.api.MoveResult;
import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;
import com.checkers.patterns.BoardFactory;
import com.checkers.patterns.TurnState;
import com.checkers.patterns.WhiteTurnState;

/**
 * Coordinates the board, turn states, and rule validators.
 * It only orchestrates: rules live in MoveValidator, drawing in BoardRenderer,
 * win conditions in GameStatusChecker.
 * Thread-safe: facade methods are synchronized, so each move is atomic.
 */
public class CheckersEngine implements CheckersFacade {
    private final Board board;
    private final MoveValidator moveValidator;
    private final BoardRenderer boardRenderer;
    private final GameStatusChecker statusChecker;
    private TurnState turnState;

    public CheckersEngine(BoardFactory boardFactory) {
        this.board = boardFactory.createBoard();
        this.turnState = new WhiteTurnState();
        this.moveValidator = new MoveValidator();
        this.boardRenderer = new BoardRenderer();
        this.statusChecker = new GameStatusChecker();
    }

    @Override
    public synchronized MoveResult makeMove(PieceColor player, Move move) {
        if (isGameOver()) {
            return MoveResult.GAME_OVER;
        }
        if (player != turnState.getCurrentPlayer()) {
            return MoveResult.NOT_YOUR_TURN;
        }
        if (!moveValidator.isValidMove(board, player, move)) {
            return MoveResult.INVALID_MOVE;
        }
        if (moveValidator.isCaptureMove(move)) {
            board.removePiece(move.getJumpedPosition());
        }
        board.movePiece(move);
        turnState = turnState.nextTurn();
        return MoveResult.OK;
    }

    @Override
    public synchronized PieceColor getCurrentTurn() {
        return turnState.getCurrentPlayer();
    }

    @Override
    public synchronized String renderBoard() {
        return boardRenderer.render(board);
    }

    @Override
    public synchronized boolean isGameOver() {
        return statusChecker.isGameOver(board);
    }

    @Override
    public synchronized PieceColor getWinner() {
        return statusChecker.getWinner(board);
    }
}