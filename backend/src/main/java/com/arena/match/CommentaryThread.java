package com.arena.match;

/**
 * Member 4 (M4 - TLO 5.1): Single Consumer Thread waiting on LiveScoreboard via wait()/notifyAll().
 */
public class CommentaryThread extends Thread {
    private final LiveScoreboard scoreboard;

    public CommentaryThread(LiveScoreboard scoreboard) {
        super("CommentaryThread-1");
        this.scoreboard = scoreboard;
    }

    @Override
    public void run() {
        while (scoreboard.isSimulationActive()) {
            try {
                MatchEvent event = scoreboard.consumeEvent();
                if (event != null) {
                    String commentary = EventParser.formatCommentary(event);
                    scoreboard.addCommentary(commentary);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
