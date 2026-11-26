package com.queryprocessing.util;

// Utility: Wraps System.nanoTime() for precise timing of algorithm execution.\

public class QueryTimer {
    private long startTime;
    private long endTime;
    private boolean running;

    public void start() {
        startTime = System.nanoTime();
        running = true;
    }

    public void stop() {
        endTime = System.nanoTime();
        running = false;
    }

    public long getElapsedNs() {
        if (running) return System.nanoTime() - startTime;
        return endTime - startTime;
    }

    public double getElapsedMs() {
        return getElapsedNs() / 1_000_000.0;
    }

    public void reset() {
        startTime = 0;
        endTime = 0;
        running = false;
    }
}
