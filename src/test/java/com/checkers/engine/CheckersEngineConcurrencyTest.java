package com.checkers.engine;

import com.checkers.api.MoveResult;
import com.checkers.model.Move;
import com.checkers.model.PieceColor;
import com.checkers.model.Position;
import com.checkers.patterns.StandardBoardFactory;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CheckersEngineConcurrencyTest {
    private static Move move(String from, String to) {
        return new Move(Position.fromNotation(from), Position.fromNotation(to));
    }

    /** Two threads submit different legal white moves at once: exactly one may succeed. */
    @Test
    void onlyOneOfTwoSimultaneousMovesIsAccepted() throws InterruptedException {
        for (int attempt = 0; attempt < 200; attempt++) {
            CheckersEngine engine = new CheckersEngine(new StandardBoardFactory());
            AtomicInteger accepted = new AtomicInteger();
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch go = new CountDownLatch(1);

            Runnable first = () -> submit(engine, move("A3", "B4"), accepted, ready, go);
            Runnable second = () -> submit(engine, move("C3", "D4"), accepted, ready, go);
            Thread t1 = new Thread(first);
            Thread t2 = new Thread(second);
            t1.start();
            t2.start();
            ready.await();
            go.countDown();
            t1.join();
            t2.join();

            assertEquals(1, accepted.get(), "Both moves accepted on attempt " + attempt);
            assertEquals(PieceColor.BLACK, engine.getCurrentTurn());
        }
    }

    private static void submit(CheckersEngine engine, Move move, AtomicInteger accepted,
                               CountDownLatch ready, CountDownLatch go) {
        ready.countDown();
        try {
            go.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        if (engine.makeMove(PieceColor.WHITE, move) == MoveResult.OK) {
            accepted.incrementAndGet();
        }
    }
}