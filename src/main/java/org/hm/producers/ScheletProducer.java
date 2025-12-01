package org.hm.producers;


import org.hm.models.ScheletDeRobot;

import java.util.concurrent.BlockingQueue;

public class ScheletProducer implements Runnable {
    private BlockingQueue<ScheletDeRobot> queue;
    private int delay;

    public ScheletProducer(BlockingQueue<ScheletDeRobot> queue, int delay) {
        this.queue = queue;
        this.delay = delay;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(delay);
                ScheletDeRobot schelet = new ScheletDeRobot();
                queue.put(schelet);
                System.out.println("Creat schelet #" + schelet.getId());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}