package com.arena.stats;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Member 1 (M1 & M2 - TLO 1.2, 2.1, 2.2): 2D Array Scores[team][round], Overloaded Constructors,
 * 'this' keyword, static/final members, Non-static Inner Class, and Recursive Knockout Rounds.
 */
public class TournamentMatrix {
    public static final String TOURNAMENT_NAME = "SMVITM Bantakal Premier League";

    private final String[] teams;
    private final int[][] scores; // 2D Array: Scores[team][round]

    // 1. Default Constructor chaining via this()
    public TournamentMatrix() {
        this(
            new String[]{"SMVITM Strikers", "Bantakal Blasters", "Udupi Royals", "Coastal Titans"},
            new int[][]{
                {178, 192, 165},
                {164, 185, 179},
                {152, 170, 188},
                {149, 161, 172}
            }
        );
    }

    // 2. Parameterized Constructor
    public TournamentMatrix(String[] teams, int[][] initialScores) {
        this.teams = Arrays.copyOf(teams, teams.length);
        this.scores = new int[initialScores.length][];
        for (int i = 0; i < initialScores.length; i++) {
            this.scores[i] = Arrays.copyOf(initialScores[i], initialScores[i].length);
        }
    }

    // 3. Copy Constructor
    public TournamentMatrix(TournamentMatrix other) {
        this(other.teams, other.scores);
    }

    /**
     * Member 1 (M2 - TLO 2.2): Non-static Inner Class encapsulating a single knockout match node.
     */
    public class BracketMatch {
        private final String roundName;
        private final String teamA;
        private final String teamB;
        private final int scoreA;
        private final int scoreB;
        private final String winner;

        public BracketMatch(String roundName, String teamA, int scoreA, String teamB, int scoreB, String winner) {
            this.roundName = roundName;
            this.teamA = teamA;
            this.scoreA = scoreA;
            this.teamB = teamB;
            this.scoreB = scoreB;
            this.winner = winner;
        }

        public String getRoundName() { return roundName; }
        public String getTeamA() { return teamA; }
        public String getTeamB() { return teamB; }
        public int getScoreA() { return scoreA; }
        public int getScoreB() { return scoreB; }
        public String getWinner() { return winner; }

        public String toJson() {
            return String.format(
                "{\"round\":\"%s\",\"teamA\":\"%s\",\"scoreA\":%d,\"teamB\":\"%s\",\"scoreB\":%d,\"winner\":\"%s\"}",
                roundName, teamA, scoreA, teamB, scoreB, winner
            );
        }
    }

    public synchronized void updateScore(int teamIndex, int roundIndex, int value) {
        if (teamIndex < 0 || teamIndex >= scores.length) {
            throw new IllegalArgumentException("Invalid team index: " + teamIndex);
        }
        if (roundIndex < 0 || roundIndex >= scores[teamIndex].length) {
            throw new IllegalArgumentException("Invalid round index: " + roundIndex);
        }
        if (value < 0) {
            throw new IllegalArgumentException("Score cannot be negative.");
        }
        scores[teamIndex][roundIndex] = value;
    }

    public synchronized int getTeamTotal(int teamIndex) {
        int sum = 0;
        for (int s : scores[teamIndex]) {
            sum += s;
        }
        return sum;
    }

    public String[] getTeams() {
        return Arrays.copyOf(teams, teams.length);
    }

    public int[][] getScores() {
        int[][] copy = new int[scores.length][];
        for (int i = 0; i < scores.length; i++) {
            copy[i] = Arrays.copyOf(scores[i], scores[i].length);
        }
        return copy;
    }

    /**
     * Member 1 (M1 - TLO 2.2): Recursive method resolving knockout rounds until 1 champion remains.
     */
    public String runKnockoutRounds(List<String> contenders, int roundNumber, List<BracketMatch> history, List<String> callStack) {
        callStack.add("runKnockoutRounds(contenders=" + contenders + ", round=" + roundNumber + ")");
        // Base Case
        if (contenders.size() == 1) {
            callStack.add("BASE CASE REACHED -> Champion: " + contenders.get(0));
            return contenders.get(0);
        }

        List<String> nextRound = new ArrayList<>();
        String roundLabel = (contenders.size() == 2) ? "Final" :
                            (contenders.size() <= 4) ? "Semi-Final" : "Round " + roundNumber;

        for (int i = 0; i < contenders.size(); i += 2) {
            if (i + 1 >= contenders.size()) {
                nextRound.add(contenders.get(i));
                continue;
            }
            String teamA = contenders.get(i);
            String teamB = contenders.get(i + 1);
            int scoreA = getScoreForTeam(teamA);
            int scoreB = getScoreForTeam(teamB);
            String winner = (scoreA >= scoreB) ? teamA : teamB;

            history.add(new BracketMatch(roundLabel, teamA, scoreA, teamB, scoreB, winner));
            nextRound.add(winner);
        }

        // Recursive step
        return runKnockoutRounds(nextRound, roundNumber + 1, history, callStack);
    }

    private int getScoreForTeam(String teamName) {
        for (int i = 0; i < teams.length; i++) {
            if (teams[i].equals(teamName)) {
                return getTeamTotal(i);
            }
        }
        return 100;
    }
}
