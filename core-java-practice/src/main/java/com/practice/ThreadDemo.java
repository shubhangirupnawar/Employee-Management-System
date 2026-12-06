package com.practice;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Demonstrates Thread, Runnable, synchronization, and ExecutorService.
 */
public final class ThreadDemo {

    public static class SafeCounter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public synchronized int getCount() {
            return count;
        }
    }

    private ThreadDemo() {
    }

    public static int runConcurrentIncrements(int threads, int incrementsPerThread) throws InterruptedException {
        SafeCounter counter = new SafeCounter();
        Thread[] workers = new Thread[threads];

        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.increment();
                }
            });
            workers[i].start();
        }

        for (Thread worker : workers) {
            worker.join();
        }
        return counter.getCount();
    }

    public static <T> T submitTask(Callable<T> task) throws ExecutionException, InterruptedException {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<T> future = pool.submit(task);
            return future.get();
        } finally {
            pool.shutdown();
        }
    }
}
