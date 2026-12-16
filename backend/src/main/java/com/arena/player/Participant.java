package com.arena.player;

import com.arena.stats.Rankable;

/**
 * Member 2 (M3 - TLO 3.1): Abstract Base Class at Level 1 of the inheritance hierarchy:
 * Participant (abstract) -> Player -> AllRounder -> CaptainAllRounder.
 */
public abstract class Participant implements Rankable {
    protected String name;
    protected double price; // in Lakhs

    public Participant(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Abstract methods overridden across subclasses (Dynamic Method Dispatch)
    @Override
    public abstract double calculateMVPScore();

    public abstract String getCategorySummary();

    public String getName() { return name; }
    public double getPrice() { return price; }
}
