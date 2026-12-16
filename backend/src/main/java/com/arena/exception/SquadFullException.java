package com.arena.exception;

/**
 * Member 3 (M4 - TLO 4.2): Custom Checked Exception thrown when a squad exceeds max capacity.
 */
public class SquadFullException extends Exception {
    private final int maxCapacity;

    public SquadFullException(String message, int maxCapacity) {
        super(message);
        this.maxCapacity = maxCapacity;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}
