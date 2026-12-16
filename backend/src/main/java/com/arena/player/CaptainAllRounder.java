package com.arena.player;

/**
 * Member 2 (M3 - TLO 3.1): Level 4 specialization extending AllRounder
 * (Participant -> Player -> AllRounder -> CaptainAllRounder).
 */
public class CaptainAllRounder extends AllRounder {
    private final double leadershipBonus;

    public CaptainAllRounder(String name, int runs, int wickets, double price, int catches, double leadershipBonus) {
        super(name, runs, wickets, price, catches);
        this.role = PlayerRole.IGL;
        this.leadershipBonus = leadershipBonus;
    }

    @Override
    public double calculateMVPScore() {
        return super.calculateMVPScore() + leadershipBonus;
    }

    @Override
    public String getCategorySummary() {
        return "Captain & IGL (+" + leadershipBonus + " bonus)";
    }

    @Override
    public String getRankLabel() {
        return "CaptainAllRounder (IGL)";
    }

    @Override
    public String getClassType() {
        return "CaptainAllRounder";
    }

    public double getLeadershipBonus() {
        return leadershipBonus;
    }
}
