package com.checkers.engine;

import com.checkers.engine.rules.ForwardStepRule;
import com.checkers.engine.rules.MoveRule;
import com.checkers.engine.rules.OwnPieceRule;
import com.checkers.engine.rules.SingleCaptureRule;
import com.checkers.engine.rules.TargetEmptyDarkRule;
import com.checkers.model.Board;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;

import java.util.List;

/**
 * Validates moves for Iteration 1 by composing small rules:
 * ALL basic rules must hold AND at least one movement rule (step or capture) must hold.
 * New rules (kings, mandatory capture) are added here without touching existing ones.
 */
public class MoveValidator {
    private final List<MoveRule> basicRules = List.of(new OwnPieceRule(), new TargetEmptyDarkRule());
    private final List<MoveRule> movementRules = List.of(new ForwardStepRule(), new SingleCaptureRule());

    public boolean isValidMove(Board board, PieceColor player, Move move) {
        if (move == null) {
            return false;
        }
        return basicRules.stream().allMatch(rule -> rule.allows(board, player, move))
                && movementRules.stream().anyMatch(rule -> rule.allows(board, player, move));
    }

    public boolean isCaptureMove(Move move) {
        return move.isJump();
    }
}