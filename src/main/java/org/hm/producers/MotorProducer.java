package org.hm.producers;


import org.hm.models.MotorDeRobot;

import java.util.concurrent.BlockingQueue;

public class MotorProducer implements Runnable {
    private BlockingQueue<MotorDeRobot> queue;
    private int delay;

    public MotorProducer(BlockingQueue<MotorDeRobot> queue, int delay) {
        this.queue = queue;
        this.delay = delay;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(delay);
                MotorDeRobot motor = new MotorDeRobot();
                queue.put(motor);
                System.out.println("Creat motor #" + motor.getId());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
