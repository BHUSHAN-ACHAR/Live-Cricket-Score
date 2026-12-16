package com.arena.match;

/**
 * Immutable event model parsed from pipe-delimited input such as "SIX|VIRAT_K|OVER_18".
 */
public class MatchEvent {
    private final String eventType;
    private final String playerName;
    private final String overLabel;
    private final int runsAwarded;
    private final boolean wicket;

    public MatchEvent(String eventType, String playerName, String overLabel, int runsAwarded, boolean wicket) {
        this.eventType = eventType;
        this.playerName = playerName;
        this.overLabel = overLabel;
        this.runsAwarded = runsAwarded;
        this.wicket = wicket;
    }

    public String getEventType() { return eventType; }
    public String getPlayerName() { return playerName; }
    public String getOverLabel() { return overLabel; }
    public int getRunsAwarded() { return runsAwarded; }
    public boolean isWicket() { return wicket; }
}
