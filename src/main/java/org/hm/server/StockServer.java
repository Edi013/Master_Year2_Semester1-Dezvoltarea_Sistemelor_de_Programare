package org.hm.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class StockServer {

    private static final int PORT = 5000;

    private static final Map<String, Set<ClientHandler>> symbolSubscribers = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("Server started on port " + PORT);

        new Thread(new StockPriceGenerator(symbolSubscribers)).start();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket, symbolSubscribers);
                System.out.println("Client connected id "+handler.getClientId()+": " + socket);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
