package com.arena.player;

/**
 * Member 5 (M5 - TLO 5.2): Enum defining valid tournament player roles.
 */
public enum PlayerRole {
    BATSMAN("Batsman"),
    BOWLER("Bowler"),
    ALL_ROUNDER("All-Rounder"),
    IGL("In-Game Leader (IGL)");

    private final String displayName;

    PlayerRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
