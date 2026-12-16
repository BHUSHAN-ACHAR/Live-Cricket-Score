package com.arena.player;

/**
 * Member 2 (M3 - TLO 3.1): Level 3 class extending Player (Participant -> Player -> AllRounder).
 * Overrides calculateMVPScore() and getCategorySummary().
 */
public class AllRounder extends Player {
    private final int catches;

    public AllRounder(String name, int runs, int wickets, double price, int catches) {
        super(name, PlayerRole.ALL_ROUNDER, runs, wickets, price);
        this.catches = catches;
    }

    @Override
    public double calculateMVPScore() {
        return ((runs * 1.0) + (wickets * 22.0) + (catches * 8.0)) * 1.15;
    }

    @Override
    public String getCategorySummary() {
        return "All-Rounder (" + catches + " catches)";
    }

    @Override
    public String getRankLabel() {
        return "AllRounder";
    }

    @Override
    public String getClassType() {
        return "AllRounder";
    }

    public int getCatches() {
        return catches;
    }
}
