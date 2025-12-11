package com.example.dataprocessing;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting Data Processing System (Java)");
        
        int queueCapacity = 5;
        int numberOfWorkers = 3;
        int numberOfTasks = 10;
        
        SharedQueue sharedQueue = new SharedQueue(queueCapacity);
        ExecutorService executor = Executors.newFixedThreadPool(numberOfWorkers);

        // Start workers
        for (int i = 1; i <= numberOfWorkers; i++) {
            executor.submit(new Worker(sharedQueue, "Worker-" + i));
        }

        // Producer: Add tasks to the queue
        try {
            for (int i = 1; i <= numberOfTasks; i++) {
                String task = "Task-" + i;
                sharedQueue.addTask(task);
                Thread.sleep(200); // Simulate task generation time
            }
            
            // Allow some time for workers to pick up the last tasks before signalling finish
            // (Strictly speaking, setting finished ensures they process what's left then exit)
            sharedQueue.setFinished();
            
        } catch (InterruptedException e) {
            System.err.println("Main thread interrupted during task generation.");
        }

        // Shutdown executor and wait for workers to finish
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }

        System.out.println("Data Processing System (Java) completed.");
    }
}
