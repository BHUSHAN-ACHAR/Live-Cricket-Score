package com.arena.match;

import java.util.Random;

/**
 * Member 4 (M4 - TLO 2.1, 5.1): Producer Thread generating live cricket ball events.
 */
public class MatchSimulatorThread extends Thread {
    private final LiveScoreboard scoreboard;
    private final int deliveriesToSimulate;
    private final String[] players;
    private final Random random = new Random();

    private static final String[] EVENT_TYPES = {"SIX", "FOUR", "SINGLE", "DOUBLE", "DOT", "WICKET"};

    public MatchSimulatorThread(String name, LiveScoreboard scoreboard, int deliveriesToSimulate, String[] players) {
        super(name);
        this.scoreboard = scoreboard;
        this.deliveriesToSimulate = deliveriesToSimulate;
        this.players = players;
    }

    @Override
    public void run() {
        for (int i = 0; i < deliveriesToSimulate && scoreboard.isSimulationActive(); i++) {
            try {
                Thread.sleep(1200 + random.nextInt(600));
                String type = EVENT_TYPES[random.nextInt(EVENT_TYPES.length)];
                String player = players[random.nextInt(players.length)];
                int overNum = (scoreboard.getBallsBowled() / 6) + 1;
                String raw = type + "|" + player + "|OVER_" + overNum;
                scoreboard.publishEvent(raw, getName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
