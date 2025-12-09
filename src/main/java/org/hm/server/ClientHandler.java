package org.hm.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final UUID clientId;

    private final Map<String, Set<ClientHandler>> subscribersMap;
    private final Set<String> mySymbols = ConcurrentHashMap.newKeySet();

    public ClientHandler(Socket socket, Map<String, Set<ClientHandler>> subscribersMap) throws IOException {
        this.socket = socket;
        this.subscribersMap = subscribersMap;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        clientId = UUID.randomUUID();
    }

    public UUID getClientId() {
        return clientId;
    }

    @Override
    public void run() {
        try {
            out.println("Connected to server client with ID "+clientId+" . Commands: ADD <SYMBOL>, DEL <SYMBOL>, QUIT");
            String line;

            while ((line = in.readLine()) != null) {
                System.out.println("Client "+clientId+" says: " + line);
                String[] parts = line.split(" ");

                if (parts.length == 2 && parts[0].equalsIgnoreCase("ADD")) {
                    if (mySymbols.size() >= 5) {
                        out.println("Maximum 5 symbols allowed!");
                        continue;
                    }
                    addSymbol(parts[1].toUpperCase());
                } else if (parts.length == 2 && parts[0].equalsIgnoreCase("DEL")) {
                    removeSymbol(parts[1].toUpperCase());
                } else if (parts[0].equalsIgnoreCase("QUIT")) {
                    closeConnection();
                    break;
                } else {
                    out.println("Invalid command.");
                }
            }
        } catch (IOException e) {
            System.out.println("Client "+clientId+" disconnected.");
        } finally {
            closeConnection();
        }
    }

    private void addSymbol(String symbol) {
        mySymbols.add(symbol);
        subscribersMap.putIfAbsent(symbol, ConcurrentHashMap.newKeySet());
        subscribersMap.get(symbol).add(this);

        out.println("Symbol added: " + symbol);
    }

    private void removeSymbol(String symbol) {
        mySymbols.remove(symbol);
        if (subscribersMap.containsKey(symbol)) {
            subscribersMap.get(symbol).remove(this);
        }
        out.println("Symbol removed: " + symbol);
    }

    private void closeConnection() {
        try {
            for (String s : mySymbols)
                subscribersMap.getOrDefault(s, Collections.emptySet()).remove(this);

            socket.close();
        } catch (IOException ignored) {}
    }

    public void sendUpdate(String message) {
        out.println(message);
    }
}
