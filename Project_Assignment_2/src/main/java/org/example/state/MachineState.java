package org.example.state;

public class MachineState {
    private final int maxSeconds;
    private int remainingSeconds;
    private boolean running = true;

    public MachineState(int maxSeconds) {
        this.maxSeconds = maxSeconds;
        this.remainingSeconds = maxSeconds;
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized void stop() {
        running = false;
    }

    public synchronized int getRemainingSeconds() {
        return remainingSeconds;
    }

    public synchronized void decreaseRemainingSeconds() {
        remainingSeconds--;
    }

    public synchronized void resetRemainingSeconds() {
        remainingSeconds = maxSeconds;
    }
}