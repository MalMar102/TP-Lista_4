package com.checkers.server;

import com.checkers.api.CheckersFacade;
import com.checkers.model.PieceColor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Supplier;

public class GameServer {
    record Seat(GameSession session, PieceColor color) {
    }

    private final int port;
    private final Supplier<CheckersFacade> facadeSupplier;
    private ServerSocket serverSocket;
    private GameSession currentSession;
    private volatile boolean running;

    public GameServer(int port, Supplier<CheckersFacade> facadeSupplier) {
        this.port = port;
        this.facadeSupplier = facadeSupplier;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        new Thread(this::acceptLoop, "accept-loop").start();
    }

    public int getPort() {
        return serverSocket.getLocalPort();
    }

    public void stop() throws IOException {
        running = false;
        serverSocket.close();
    }

    synchronized Seat seat(GameObserver observer) {
        if (currentSession == null || currentSession.isFull() || currentSession.isClosed()) {
            currentSession = new GameSession(facadeSupplier.get());
        }
        return new Seat(currentSession, currentSession.join(observer));
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                Thread handler = new Thread(new ClientHandler(socket, this), "client-handler");
                handler.setDaemon(true);
                handler.start();
            } catch (IOException e) {
                if (!running || serverSocket.isClosed()) {
                    return;
                }
            }
        }
    }
}
