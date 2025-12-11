package com.example.dataprocessing;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class SharedQueue {
    private final Queue<String> queue;
    private final int capacity;
    private final Lock lock;
    private final Condition notFull;
    private final Condition notEmpty;
    private boolean isFinished;

    public SharedQueue(int capacity) {
        this.queue = new LinkedList<>();
        this.capacity = capacity;
        this.lock = new ReentrantLock();
        this.notFull = lock.newCondition();
        this.notEmpty = lock.newCondition();
        this.isFinished = false;
    }

    public void addTask(String task) throws InterruptedException {
        lock.lock();
        try {
            while (queue.size() == capacity) {
                // Wait until space is available
                notFull.await();
            }
            queue.add(task);
            System.out.println(Thread.currentThread().getName() + " added task: " + task);
            // Signal waiting workers that a task is available
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public String getTask() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                if (isFinished) {
                    return null; // Queue is empty and no more tasks will be added
                }
                // Wait until a task is available
                notEmpty.await();
            }
            String task = queue.poll();
            System.out.println(Thread.currentThread().getName() + " retrieved task: " + task);
            // Signal producers that space is available
            notFull.signal();
            return task;
        } finally {
            lock.unlock();
        }
    }

    public void setFinished() {
        lock.lock();
        try {
            isFinished = true;
            // Wake up all waiting threads so they can check the isFinished flag and exit
            notEmpty.signalAll();
        } finally {
            lock.unlock();
        }
    }
}
