package com.arena.match;

/**
 * Member 5 (M5 - TLO 1.1, 5.2): String parsing & formatting for pipe-delimited inputs like "SIX|VIRAT_K|OVER_18".
 */
public class EventParser {
    public static MatchEvent parse(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            throw new IllegalArgumentException("Event string cannot be empty.");
        }

        String[] parts = rawInput.trim().split("\\|");
        if (parts.length != 3) {
            throw new IllegalArgumentException(
                "Invalid event format. Expected EVENT|PLAYER|OVER (e.g., SIX|VIRAT_K|OVER_18)"
            );
        }

        String type = parts[0].trim().toUpperCase();
        String player = parts[1].trim().replace("_", " ");
        String over = parts[2].trim().toUpperCase();

        if (player.isEmpty() || over.isEmpty()) {
            throw new IllegalArgumentException("Player name and over label must not be blank.");
        }

        int runs = 0;
        boolean wicket = false;
        switch (type) {
            case "SIX": runs = 6; break;
            case "FOUR": runs = 4; break;
            case "DOUBLE": runs = 2; break;
            case "SINGLE": runs = 1; break;
            case "DOT": runs = 0; break;
            case "WIDE": runs = 1; break;
            case "WICKET": runs = 0; wicket = true; break;
            default:
                throw new IllegalArgumentException("Unsupported event type: " + type);
        }

        return new MatchEvent(type, player, over, runs, wicket);
    }

    public static String formatCommentary(MatchEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(event.getOverLabel()).append("] ");
        switch (event.getEventType()) {
            case "SIX":
                sb.append("MASSIVE SIX! ").append(event.getPlayerName()).append(" sends it into the stands (+6)!");
                break;
            case "FOUR":
                sb.append("CRACKING FOUR! ").append(event.getPlayerName()).append(" pierces the infield (+4).");
                break;
            case "WICKET":
                sb.append("OUT! Big breakthrough as ").append(event.getPlayerName()).append(" departs!");
                break;
            case "DOT":
                sb.append("Dot ball — tight line to ").append(event.getPlayerName()).append(".");
                break;
            default:
                sb.append(event.getPlayerName()).append(" picks up ").append(event.getRunsAwarded()).append(" run(s).");
        }
        return sb.toString();
    }
}
