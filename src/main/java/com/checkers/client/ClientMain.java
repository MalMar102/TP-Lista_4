package com.checkers.client;

import com.checkers.network.Protocol;

import java.io.IOException;

public class ClientMain {
    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : Protocol.DEFAULT_PORT;
        ConsoleUI ui = new ConsoleUI(System.in, System.out);
        try (GameClient client = new GameClient(host, port, ui::onServerMessage)) {
            client.connect();
            ui.run(client::sendMove);
        } catch (IOException e) {
            System.err.println("Cannot connect to " + host + ":" + port + " - " + e.getMessage());
        }
    }
}
