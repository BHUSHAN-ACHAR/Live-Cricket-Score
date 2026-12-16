package com.arena.player;

import com.arena.exception.BudgetExceededException;
import com.arena.exception.SquadFullException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Member 3 (M4 - TLO 4.2, 5.2): Manages squad roster with custom exceptions, wrapper classes, and validation.
 */
public class SquadManager {
    private final Integer maxSquadSize; // Wrapper class Integer
    private final Double maxBudget;     // Wrapper class Double
    private double spentBudget = 0.0;
    private final List<Player> squad = new ArrayList<>();

    public SquadManager(int maxSquadSize, double maxBudget) {
        this.maxSquadSize = Integer.valueOf(maxSquadSize);
        this.maxBudget = Double.valueOf(maxBudget);
    }

    public synchronized void addPlayer(Player player) throws SquadFullException, BudgetExceededException {
        if (player == null || player.getName() == null || player.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        if (player.getPrice() <= 0) {
            throw new IllegalArgumentException("Player price must be positive.");
        }
        if (squad.size() >= maxSquadSize) {
            throw new SquadFullException(
                "SquadFullException: Squad is full! Maximum allowed players = " + maxSquadSize,
                maxSquadSize
            );
        }
        if (spentBudget + player.getPrice() > maxBudget) {
            double remaining = maxBudget - spentBudget;
            throw new BudgetExceededException(
                String.format("BudgetExceededException: Cannot add %s (%.1fL). Remaining budget is %.1fL.",
                    player.getName(), player.getPrice(), remaining),
                remaining,
                player.getPrice()
            );
        }
        squad.add(player);
        spentBudget += player.getPrice();
    }

    public synchronized boolean removePlayer(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        for (int i = 0; i < squad.size(); i++) {
            Player p = squad.get(i);
            if (p.getName().equalsIgnoreCase(playerName.trim())) {
                spentBudget = Math.max(0.0, spentBudget - p.getPrice());
                squad.remove(i);
                return true;
            }
        }
        return false;
    }

    public synchronized List<Player> getRankedSquad() {
        List<Player> sorted = new ArrayList<>(squad);
        Collections.sort(sorted);
        return sorted;
    }

    public synchronized int getSquadSize() { return squad.size(); }
    public int getMaxSquadSize() { return maxSquadSize; }
    public synchronized double getSpentBudget() { return spentBudget; }
    public double getMaxBudget() { return maxBudget; }
}
