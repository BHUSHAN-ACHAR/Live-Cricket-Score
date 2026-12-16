package com.arena.match;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Member 4 (M4 - TLO 5.1): Thread-safe shared monitor using synchronized, wait(), and notifyAll().
 */
public class LiveScoreboard {
    private int totalRuns = 142;
    private int wickets = 3;
    private int ballsBowled = 96; // 16.0 overs
    private final Deque<MatchEvent> eventQueue = new ArrayDeque<>();
    private final List<String> commentaryFeed = new ArrayList<>();
    private volatile boolean simulationActive = false;
    private String lastThreadActivity = "Idle — ready to start MatchSimulatorThreads";

    public synchronized void publishEvent(String rawEvent, String producerName) {
        MatchEvent event = EventParser.parse(rawEvent);
        totalRuns += event.getRunsAwarded();
        if (event.isWicket() && wickets < 10) {
            wickets++;
        }
        if (!"WIDE".equals(event.getEventType())) {
            ballsBowled++;
        }
        eventQueue.addLast(event);
        lastThreadActivity = producerName + " produced [" + rawEvent + "] -> notifyAll()";
        notifyAll();
    }

    public synchronized MatchEvent consumeEvent() throws InterruptedException {
        while (eventQueue.isEmpty() && simulationActive) {
            lastThreadActivity = "CommentaryThread waiting via wait()...";
            wait();
        }
        if (eventQueue.isEmpty()) {
            return null;
        }
        return eventQueue.removeFirst();
    }

    public synchronized void addCommentary(String line) {
        commentaryFeed.add(0, line);
        if (commentaryFeed.size() > 30) {
            commentaryFeed.remove(commentaryFeed.size() - 1);
        }
        lastThreadActivity = "CommentaryThread published live update";
    }

    public synchronized void setSimulationActive(boolean active) {
        this.simulationActive = active;
        notifyAll();
    }

    public boolean isSimulationActive() {
        return simulationActive;
    }

    public synchronized int getTotalRuns() { return totalRuns; }
    public synchronized int getWickets() { return wickets; }
    public synchronized int getBallsBowled() { return ballsBowled; }
    public synchronized String getOversFormatted() { return (ballsBowled / 6) + "." + (ballsBowled % 6); }
    public synchronized double getRunRate() {
        return ballsBowled == 0 ? 0.0 : (totalRuns * 6.0) / ballsBowled;
    }
    public synchronized List<String> getCommentaryFeed() { return new ArrayList<>(commentaryFeed); }
    public synchronized String getLastThreadActivity() { return lastThreadActivity; }
}
