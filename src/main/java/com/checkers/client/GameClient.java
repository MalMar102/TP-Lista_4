package com.checkers.client;

import com.checkers.model.Move;
import com.checkers.network.MoveParser;
import com.checkers.network.Protocol;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class GameClient implements AutoCloseable {
    private final String host;
    private final int port;
    private final Consumer<String> listener;
    private Socket socket;
    private PrintWriter writer;

    public GameClient(String host, int port, Consumer<String> listener) {
        this.host = host;
        this.port = port;
        this.listener = listener;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        Thread readerThread = new Thread(() -> readLoop(reader), "client-reader");
        readerThread.setDaemon(true);
        readerThread.start();
    }

    public void sendMove(Move move) {
        writer.println(Protocol.message(Protocol.MOVE, MoveParser.format(move)));
    }

    @Override
    public void close() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }

    private void readLoop(BufferedReader reader) {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                listener.accept(line);
            }
        } catch (IOException ignored) {
        }
        listener.accept(Protocol.DISCONNECTED);
    }
}
