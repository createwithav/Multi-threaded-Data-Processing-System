package com.example.dataprocessing;

import java.util.Random;

public class Worker implements Runnable {
    private final SharedQueue sharedQueue;
    private final String name;
    private final Random random;

    public Worker(SharedQueue sharedQueue, String name) {
        this.sharedQueue = sharedQueue;
        this.name = name;
        this.random = new Random();
    }

    @Override
    public void run() {
        System.out.println(name + " started.");
        try {
            while (true) {
                String task = sharedQueue.getTask();
                if (task == null) {
                    System.out.println(name + " received shutdown signal.");
                    break;
                }
                processTask(task);
            }
        } catch (InterruptedException e) {
            System.err.println(name + " was interrupted.");
            Thread.currentThread().interrupt(); // Restore interrupted status
        } catch (Exception e) {
            System.err.println(name + " encountered an error: " + e.getMessage());
        } finally {
            System.out.println(name + " finished execution.");
        }
    }

    private void processTask(String task) throws InterruptedException {
        // Simulate computational work
        int delay = 500 + random.nextInt(1000); // 500ms to 1500ms
        Thread.sleep(delay);
        System.out.println(name + " processed " + task);
    }
}
