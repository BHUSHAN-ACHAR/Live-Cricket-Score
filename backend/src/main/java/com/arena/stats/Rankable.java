package com.arena.stats;

/**
 * Member 2 (M3 - TLO 3.2): Interface with abstract, default, static, and private methods (JDK 9+).
 */
public interface Rankable extends Comparable<Rankable> {
    double calculateMVPScore();
    String getRankLabel();

    @Override
    default int compareTo(Rankable other) {
        return Double.compare(other.calculateMVPScore(), this.calculateMVPScore());
    }

    // Default method delegating to private helper method
    default String getFormattedRankBadge() {
        return buildBadge(getRankLabel(), calculateMVPScore());
    }

    // Static utility method in interface
    static String formatScore(double score) {
        return String.format("%.2f pts", score);
    }

    // Private helper method in interface (JDK 9+)
    private String buildBadge(String label, double score) {
        return "[" + label + " | MVP: " + formatScore(score) + "]";
    }
}
