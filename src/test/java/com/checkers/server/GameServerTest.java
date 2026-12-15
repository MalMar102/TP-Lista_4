package com.checkers.server;

import com.checkers.api.MockCheckersFacade;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameServerTest {
    private GameServer server;
    private final List<TestClient> clients = new ArrayList<>();

    @BeforeEach
    void startServer() throws IOException {
        server = new GameServer(0, MockCheckersFacade::new);
        server.start();
    }

    @AfterEach
    void stopServer() throws IOException {
        for (TestClient client : clients) {
            client.close();
        }
        server.stop();
    }

    private TestClient connect() throws IOException {
        TestClient client = new TestClient(server.getPort());
        clients.add(client);
        return client;
    }

    private TestClient[] startGame() throws IOException {
        TestClient white = connect();
        assertEquals("ROLE WHITE", white.read());
        assertEquals("WAIT", white.read());
        TestClient black = connect();
        assertEquals("ROLE BLACK", black.read());
        for (TestClient client : new TestClient[]{white, black}) {
            assertEquals("START", client.read());
            assertEquals("BOARD [MOCK BOARD]", client.read());
            assertEquals("TURN WHITE", client.read());
        }
        return new TestClient[]{white, black};
    }

    @Test
    void twoClientsAreMatchedIntoOneGame() throws IOException {
        startGame();
    }

    @Test
    void moveIsVerifiedAndSentToBothClients() throws IOException {
        TestClient[] players = startGame();

        players[0].send("MOVE A3-B4");

        for (TestClient player : players) {
            assertEquals("MOVED WHITE A3-B4", player.read());
            assertEquals("BOARD [MOCK BOARD]", player.read());
            assertEquals("TURN BLACK", player.read());
        }
    }

    @Test
    void outOfTurnMoveIsRejectedOnlyForSender() throws IOException {
        TestClient[] players = startGame();

        players[1].send("MOVE B6-A5");
        assertEquals("REJECTED NOT_YOUR_TURN", players[1].read());

        players[0].send("MOVE A3-B4");
        assertEquals("MOVED WHITE A3-B4", players[0].read());
    }

    @Test
    void malformedMoveIsRejectedByServer() throws IOException {
        TestClient[] players = startGame();

        players[0].send("MOVE xyz");

        assertEquals("REJECTED BAD_FORMAT", players[0].read());
    }

    @Test
    void playersAlternateTurns() throws IOException {
        TestClient[] players = startGame();

        players[0].send("MOVE A3-B4");
        players[1].send("MOVE B6-A5");

        for (TestClient player : players) {
            player.read();
            player.read();
            player.read();
            assertEquals("MOVED BLACK B6-A5", player.read());
            assertEquals("BOARD [MOCK BOARD]", player.read());
            assertEquals("TURN WHITE", player.read());
        }
    }

    @Test
    void disconnectNotifiesOpponent() throws IOException {
        TestClient[] players = startGame();

        players[0].close();

        assertEquals("OPPONENT_LEFT", players[1].read());
    }

    @Test
    void thirdAndFourthClientsStartSeparateGame() throws IOException {
        startGame();

        TestClient third = connect();
        assertEquals("ROLE WHITE", third.read());
        assertEquals("WAIT", third.read());
        TestClient fourth = connect();
        assertEquals("ROLE BLACK", fourth.read());
        assertEquals("START", fourth.read());
    }

    @Test
    void gamesAreIndependent() throws IOException {
        TestClient[] first = startGame();
        TestClient[] second = startGame();

        first[0].send("MOVE A3-B4");
        assertEquals("MOVED WHITE A3-B4", first[1].read());

        second[0].send("MOVE C3-D4");
        assertEquals("MOVED WHITE C3-D4", second[1].read());
    }

    private static class TestClient implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader reader;
        private final PrintWriter writer;

        TestClient(int port) throws IOException {
            socket = new Socket("localhost", port);
            socket.setSoTimeout(5000);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        }

        String read() throws IOException {
            return reader.readLine();
        }

        void send(String line) {
            writer.println(line);
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }
}
