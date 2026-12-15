package com.checkers.server;

import com.checkers.api.MockCheckersFacade;
import com.checkers.network.Protocol;

import java.io.IOException;

public class ServerMain {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : Protocol.DEFAULT_PORT;
        GameServer server = new GameServer(port, MockCheckersFacade::new);
        server.start();
        System.out.println("Checkers server listening on port " + server.getPort());
    }
}
