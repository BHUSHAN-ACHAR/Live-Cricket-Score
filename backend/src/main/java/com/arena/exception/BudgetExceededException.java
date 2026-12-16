package com.arena.exception;

/**
 * Member 3 (M4 - TLO 4.2): Custom Checked Exception thrown when adding a player exceeds team budget.
 */
public class BudgetExceededException extends Exception {
    private final double remainingBudget;
    private final double requestedCost;

    public BudgetExceededException(String message, double remainingBudget, double requestedCost) {
        super(message);
        this.remainingBudget = remainingBudget;
        this.requestedCost = requestedCost;
    }

    public double getRemainingBudget() {
        return remainingBudget;
    }

    public double getRequestedCost() {
        return requestedCost;
    }
}
