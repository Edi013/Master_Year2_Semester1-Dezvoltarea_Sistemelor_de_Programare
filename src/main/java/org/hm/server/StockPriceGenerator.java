package org.hm.server;

import java.util.*;
import java.util.concurrent.*;

public class StockPriceGenerator implements Runnable {

    private final Map<String, Set<ClientHandler>> subscribers;
    private final Map<String, Double> lastPrices = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public StockPriceGenerator(Map<String, Set<ClientHandler>> subscribers) {
        this.subscribers = subscribers;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(10000);
            } catch (InterruptedException ignored) {}

            for (String symbol : subscribers.keySet()) {
                double last = lastPrices.getOrDefault(symbol, 100.0);
                double newPrice = last + (random.nextDouble() * 2 - 1);
                lastPrices.put(symbol, newPrice);

                double diff = newPrice - last;
                double percent = (diff / last) * 100;

                String update = String.format("%s %.2f %.2f (%.2f%%)",
                        symbol, newPrice, diff, percent);

                for (ClientHandler ch : subscribers.get(symbol)) {
                    ch.sendUpdate(update);
                }
            }
        }
    }
}

