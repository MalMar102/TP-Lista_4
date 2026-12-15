package com.checkers.server;

import com.checkers.network.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

class ClientHandler implements Runnable, GameObserver {
    private final Socket socket;
    private final GameServer server;
    private volatile PrintWriter writer;

    ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try (Socket client = socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)) {
            writer = out;
            GameServer.Seat seat = server.seat(this);
            if (seat.color() == null) {
                update(Protocol.message(Protocol.REJECTED, Protocol.SESSION_UNAVAILABLE));
                return;
            }
            try {
                String line;
                while ((line = reader.readLine()) != null) {
                    seat.session().handleLine(seat.color(), line);
                }
            } finally {
                seat.session().leave(seat.color());
            }
        } catch (IOException ignored) {
        }
    }

    @Override
    public synchronized void update(String message) {
        PrintWriter out = writer;
        if (out != null) {
            out.println(message);
        }
    }
}
