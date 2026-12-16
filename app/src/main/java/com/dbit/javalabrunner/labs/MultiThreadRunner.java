package com.dbit.javalabrunner.labs;

import java.util.Random;

/**
 * Multi-threaded 3-Thread Pipeline (Module 5 & Lab #8).
 * Thread 1: Generates a random integer every 1 second.
 * Thread 2: Computes and emits the square of the number.
 * Thread 3: Computes and emits the cube of the number.
 */
public class MultiThreadRunner {

    public interface Listener {
        void onLog(String line);
        void onStateChanged(boolean running);
    }

    private final Listener listener;
    private volatile boolean running = false;
    private int currentNumber = 0;
    private boolean squareReady = false;
    private boolean cubeReady = false;

    private Thread t1, t2, t3;

    public MultiThreadRunner(Listener listener) {
        this.listener = listener;
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized void start() {
        if (running) return;
        running = true;
        squareReady = false;
        cubeReady = false;
        listener.onStateChanged(true);

        t1 = new Thread(() -> {
            Random random = new Random();
            while (running) {
                synchronized (MultiThreadRunner.this) {
                    currentNumber = random.nextInt(50) + 1;
                    squareReady = true;
                    cubeReady = true;
                    listener.onLog("[Thread-1 Generator] Generated: " + currentNumber);
                    MultiThreadRunner.this.notifyAll();
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }, "GeneratorThread");

        t2 = new Thread(() -> {
            while (running) {
                synchronized (MultiThreadRunner.this) {
                    while (running && !squareReady) {
                        try {
                            MultiThreadRunner.this.wait();
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                    if (!running) break;
                    int sq = currentNumber * currentNumber;
                    listener.onLog("  [Thread-2 Square] " + currentNumber + "² = " + sq);
                    squareReady = false;
                }
            }
        }, "SquareThread");

        t3 = new Thread(() -> {
            while (running) {
                synchronized (MultiThreadRunner.this) {
                    while (running && !cubeReady) {
                        try {
                            MultiThreadRunner.this.wait();
                        } catch (InterruptedException e) {
                            return;
                        }
                    }
                    if (!running) break;
                    int cb = currentNumber * currentNumber * currentNumber;
                    listener.onLog("  [Thread-3 Cube]   " + currentNumber + "³ = " + cb);
                    cubeReady = false;
                }
            }
        }, "CubeThread");

        t2.start();
        t3.start();
        t1.start();
    }

    public synchronized void stop() {
        if (!running) return;
        running = false;
        notifyAll();
        if (t1 != null) t1.interrupt();
        if (t2 != null) t2.interrupt();
        if (t3 != null) t3.interrupt();
        listener.onStateChanged(false);
    }
}
