package com.checkers.server;

import com.checkers.api.CheckersFacade;
import com.checkers.api.MockCheckersFacade;
import com.checkers.api.MoveResult;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {
    private GameSession session;
    private List<String> white;
    private List<String> black;
    private PieceColor whiteColor;
    private PieceColor blackColor;

    @BeforeEach
    void setUp() {
        session = new GameSession(new MockCheckersFacade());
        white = new ArrayList<>();
        black = new ArrayList<>();
    }

    private void joinBoth() {
        whiteColor = session.join(white::add);
        blackColor = session.join(black::add);
        white.clear();
        black.clear();
    }

    @Test
    void firstPlayerIsWhiteAndWaits() {
        PieceColor color = session.join(white::add);

        assertEquals(PieceColor.WHITE, color);
        assertEquals(List.of("ROLE WHITE", "WAIT"), white);
    }

    @Test
    void secondPlayerIsBlackAndGameStarts() {
        session.join(white::add);
        PieceColor color = session.join(black::add);

        assertEquals(PieceColor.BLACK, color);
        assertEquals(List.of("ROLE WHITE", "WAIT", "START", "BOARD [MOCK BOARD]", "TURN WHITE"), white);
        assertEquals(List.of("ROLE BLACK", "START", "BOARD [MOCK BOARD]", "TURN WHITE"), black);
    }

    @Test
    void thirdPlayerCannotJoin() {
        joinBoth();

        assertNull(session.join(new ArrayList<String>()::add));
        assertTrue(session.isFull());
    }

    @Test
    void validMoveIsBroadcastToBothPlayers() {
        joinBoth();

        session.handleLine(whiteColor, "MOVE A3-B4");

        List<String> expected = List.of("MOVED WHITE A3-B4", "BOARD [MOCK BOARD]", "TURN BLACK");
        assertEquals(expected, white);
        assertEquals(expected, black);
    }

    @Test
    void moveOutOfTurnIsRejectedOnlyForSender() {
        joinBoth();

        session.handleLine(blackColor, "MOVE B6-A5");

        assertEquals(List.of("REJECTED NOT_YOUR_TURN"), black);
        assertTrue(white.isEmpty());
    }

    @Test
    void malformedMoveIsRejectedAsBadFormat() {
        joinBoth();

        session.handleLine(whiteColor, "MOVE nonsense");

        assertEquals(List.of("REJECTED BAD_FORMAT"), white);
        assertTrue(black.isEmpty());
    }

    @Test
    void moveWithoutArgumentIsRejectedAsBadFormat() {
        joinBoth();

        session.handleLine(whiteColor, "MOVE");

        assertEquals(List.of("REJECTED BAD_FORMAT"), white);
    }

    @Test
    void unknownCommandIsRejected() {
        joinBoth();

        session.handleLine(whiteColor, "DANCE");

        assertEquals(List.of("REJECTED UNKNOWN_COMMAND"), white);
    }

    @Test
    void moveBeforeOpponentJoinsIsRejected() {
        session.join(white::add);
        white.clear();

        session.handleLine(PieceColor.WHITE, "MOVE A3-B4");

        assertEquals(List.of("REJECTED WAITING_FOR_OPPONENT"), white);
    }

    @Test
    void turnsAlternateAcrossMoves() {
        joinBoth();

        session.handleLine(whiteColor, "MOVE A3-B4");
        session.handleLine(blackColor, "MOVE B6-A5");

        assertEquals("MOVED BLACK B6-A5", white.get(3));
        assertEquals("TURN WHITE", white.get(5));
    }

    @Test
    void leavingNotifiesOpponentAndClosesSession() {
        joinBoth();

        session.leave(whiteColor);

        assertEquals(List.of("OPPONENT_LEFT"), black);
        assertTrue(session.isClosed());
        assertNull(session.join(new ArrayList<String>()::add));
    }

    @Test
    void leavingTwiceDoesNotNotifyAgain() {
        joinBoth();

        session.leave(whiteColor);
        session.leave(whiteColor);

        assertEquals(List.of("OPPONENT_LEFT"), black);
    }

    @Test
    void gameOverIsBroadcastWithWinner() {
        GameSession finishing = new GameSession(new FinishingFacade(PieceColor.WHITE));
        finishing.join(white::add);
        finishing.join(black::add);
        white.clear();
        black.clear();

        finishing.handleLine(PieceColor.WHITE, "MOVE A3-B4");

        List<String> expected = List.of("MOVED WHITE A3-B4", "BOARD final", "GAMEOVER WHITE");
        assertEquals(expected, white);
        assertEquals(expected, black);
    }

    @Test
    void gameOverWithoutWinnerIsBroadcastAsNone() {
        GameSession finishing = new GameSession(new FinishingFacade(null));
        finishing.join(white::add);
        finishing.join(black::add);
        white.clear();

        finishing.handleLine(PieceColor.WHITE, "MOVE A3-B4");

        assertEquals("GAMEOVER NONE", white.get(white.size() - 1));
    }

    private static class FinishingFacade implements CheckersFacade {
        private final PieceColor winner;

        FinishingFacade(PieceColor winner) {
            this.winner = winner;
        }

        @Override
        public MoveResult makeMove(PieceColor player, Move move) {
            return MoveResult.OK;
        }

        @Override
        public PieceColor getCurrentTurn() {
            return PieceColor.BLACK;
        }

        @Override
        public String renderBoard() {
            return "final";
        }

        @Override
        public boolean isGameOver() {
            return true;
        }

        @Override
        public PieceColor getWinner() {
            return winner;
        }
    }
}
