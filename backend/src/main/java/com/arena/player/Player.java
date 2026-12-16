package com.arena.player;

/**
 * Member 2 (M3 - TLO 3.1): Level 2 concrete class extending abstract class Participant.
 */
public class Player extends Participant {
    protected PlayerRole role;
    protected int runs;
    protected int wickets;

    public Player(String name, PlayerRole role, int runs, int wickets, double price) {
        super(name, price);
        this.role = role;
        this.runs = runs;
        this.wickets = wickets;
    }

    @Override
    public double calculateMVPScore() {
        return (runs * 1.0) + (wickets * 20.0);
    }

    @Override
    public String getCategorySummary() {
        return "Specialist " + role.getDisplayName();
    }

    @Override
    public String getRankLabel() {
        return "Player (" + role.name() + ")";
    }

    public String getClassType() {
        return "Player";
    }

    public PlayerRole getRole() { return role; }
    public int getRuns() { return runs; }
    public int getWickets() { return wickets; }

    public synchronized void addRuns(int r) {
        this.runs += r;
    }

    public synchronized void addWicket() {
        this.wickets += 1;
    }
}
