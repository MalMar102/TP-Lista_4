package com.checkers.api;

public interface CheckersFacade {
    boolean makeMove(String playerColor, String moveNotation);
    String getCurrentTurn();
    String renderBoard();
    boolean isGameOver();
    String getWinner();
}
