package com.arena;

import com.arena.exception.BudgetExceededException;
import com.arena.exception.SquadFullException;
import com.arena.match.CommentaryThread;
import com.arena.match.EventParser;
import com.arena.match.LiveScoreboard;
import com.arena.match.MatchEvent;
import com.arena.match.MatchSimulatorThread;
import com.arena.player.AllRounder;
import com.arena.player.CaptainAllRounder;
import com.arena.player.Participant;
import com.arena.player.Player;
import com.arena.player.PlayerRole;
import com.arena.player.SquadManager;
import com.arena.server.ArenaServer;
import com.arena.stats.Rankable;
import com.arena.stats.TournamentMatrix;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Member 1 (M1 & M2): Entry point with Switch-Driven Console Menu + Web Server Launcher.
 * Team 06 | Live Tournament Scoreboard | SMVITM, Bantakal
 */
public class Main {
    private static Path resolveFrontendPath() {
        Path direct = Paths.get("frontend").toAbsolutePath().normalize();
        if (Files.isDirectory(direct)) {
            return direct;
        }
        Path parent = Paths.get("..", "frontend").toAbsolutePath().normalize();
        if (Files.isDirectory(parent)) {
            return parent;
        }
        return direct;
    }

    public static void main(String[] args) throws Exception {
        LiveScoreboard scoreboard = new LiveScoreboard();
        SquadManager squadManager = new SquadManager(5, 50.0);
        TournamentMatrix matrix = new TournamentMatrix();
        // Copy constructor snapshot for audit/backup (TLO 2.1)
        TournamentMatrix initialMatrixSnapshot = new TournamentMatrix(matrix);

        // Seed initial squad with try-catch-finally (TLO 4.2)
        try {
            squadManager.addPlayer(new CaptainAllRounder("Virat K", 84, 1, 14.0, 2, 25.0));
            squadManager.addPlayer(new AllRounder("Hardik P", 48, 2, 11.5, 2));
            squadManager.addPlayer(new Player("Jasprit B", PlayerRole.BOWLER, 6, 4, 12.0));
        } catch (SquadFullException | BudgetExceededException e) {
            System.err.println("Initial squad error: " + e.getMessage());
        } finally {
            System.out.println("[Init-Finally] Initial squad seeded (" + squadManager.getSquadSize() + " players).");
        }

        // Seed initial commentary using sample input "SIX|VIRAT_K|OVER_18"
        MatchEvent sample = EventParser.parse("SIX|VIRAT_K|OVER_18");
        scoreboard.addCommentary(EventParser.formatCommentary(sample));

        if (args.length > 0 && "--server".equalsIgnoreCase(args[0])) {
            new ArenaServer(scoreboard, squadManager, matrix, resolveFrontendPath()).start(8080);
            return;
        }

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== TEAM 06 | " + TournamentMatrix.TOURNAMENT_NAME + " ===");
                System.out.println("Available Roles (Enum.values()): " + Arrays.toString(PlayerRole.values()));
                System.out.println("1. Start Web Server (Frontend + Backend at http://localhost:8080)");
                System.out.println("2. View Ranked Squad (Abstract Participant -> Player -> AllRounder -> CaptainAllRounder)");
                System.out.println("3. Add / Remove Player (Test Custom Exceptions + try-catch-finally)");
                System.out.println("4. Parse Live Event String (e.g., SIX|VIRAT_K|OVER_18)");
                System.out.println("5. Run Recursive Knockout Rounds (2D Array + Inner Class + Recursion)");
                System.out.println("6. Run Multi-Threaded Live Simulation (wait/notifyAll/join)");
                System.out.println("7. Exit");
                System.out.print("Choose option: ");

                if (!sc.hasNextLine()) {
                    return;
                }
                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1":
                        new ArenaServer(scoreboard, squadManager, matrix, resolveFrontendPath()).start(8080);
                        System.out.println("Press Enter to stop server...");
                        if (sc.hasNextLine()) sc.nextLine();
                        System.exit(0);
                        break;
                    case "2":
                        System.out.println("\n--- MVP Leaderboard (Dynamic Method Dispatch & Rankable) ---");
                        for (Participant p : squadManager.getRankedSquad()) {
                            Double mvpWrapper = p.calculateMVPScore(); // Wrapper autoboxing (TLO 5.2)
                            System.out.printf("%s | %s | %s | Formatted: %s%n",
                                p.getName(), p.getCategorySummary(), p.getFormattedRankBadge(),
                                Rankable.formatScore(mvpWrapper));
                        }
                        break;
                    case "3":
                        System.out.print("Type 'add' to test adding a star player or 'remove' to remove one: ");
                        String action = sc.nextLine().trim();
                        if ("add".equalsIgnoreCase(action)) {
                            System.out.print("Enter name: ");
                            String name = sc.nextLine().trim();
                            System.out.print("Enter role " + Arrays.toString(PlayerRole.values()) + ": ");
                            String roleText = sc.nextLine().trim().toUpperCase();
                            System.out.print("Enter price (Lakhs): ");
                            String priceText = sc.nextLine().trim();
                            try {
                                PlayerRole role = PlayerRole.valueOf(roleText);
                                Double price = Double.valueOf(priceText); // Wrapper class Double
                                squadManager.addPlayer(new Player(name, role, 50, 1, price));
                                System.out.println("Added " + name + " successfully!");
                            } catch (SquadFullException | BudgetExceededException | IllegalArgumentException ex) {
                                System.out.println("Caught Exception: " + ex.getMessage());
                            } finally {
                                System.out.println("[Audit-Finally] Squad count=" + squadManager.getSquadSize()
                                    + ", Spent=" + squadManager.getSpentBudget() + "L");
                            }
                        } else {
                            System.out.print("Enter player name to remove: ");
                            String name = sc.nextLine();
                            try {
                                boolean removed = squadManager.removePlayer(name);
                                System.out.println(removed ? "Removed " + name + " successfully." : "Player not found.");
                            } catch (IllegalArgumentException e) {
                                System.out.println("Validation Error: " + e.getMessage());
                            } finally {
                                System.out.println("[Audit-Finally] Removal check complete.");
                            }
                        }
                        break;
                    case "4":
                        System.out.print("Enter event (SIX|VIRAT_K|OVER_18): ");
                        try {
                            String raw = sc.nextLine();
                            MatchEvent ev = EventParser.parse(raw);
                            scoreboard.publishEvent(raw, "CLI");
                            System.out.println("Commentary: " + EventParser.formatCommentary(ev));
                        } catch (IllegalArgumentException e) {
                            System.out.println("Validation Error: " + e.getMessage());
                        } finally {
                            System.out.println("[Audit-Finally] Event string parser completed.");
                        }
                        break;
                    case "5":
                        List<TournamentMatrix.BracketMatch> history = new ArrayList<>();
                        List<String> stack = new ArrayList<>();
                        String champ = matrix.runKnockoutRounds(Arrays.asList(initialMatrixSnapshot.getTeams()), 1, history, stack);
                        history.forEach(m -> System.out.printf("[%s] %s (%d) vs %s (%d) -> Winner: %s%n",
                            m.getRoundName(), m.getTeamA(), m.getScoreA(), m.getTeamB(), m.getScoreB(), m.getWinner()));
                        System.out.println("TOURNAMENT CHAMPION: " + champ);
                        break;
                    case "6":
                        scoreboard.setSimulationActive(true);
                        CommentaryThread ct = new CommentaryThread(scoreboard);
                        MatchSimulatorThread s1 = new MatchSimulatorThread("Sim-1", scoreboard, 3, new String[]{"VIRAT_K", "ROHIT_S"});
                        MatchSimulatorThread s2 = new MatchSimulatorThread("Sim-2", scoreboard, 3, new String[]{"HARDIK_P", "SURYA_Y"});
                        ct.start(); s1.start(); s2.start();
                        s1.join(); s2.join();
                        Thread.sleep(500);
                        scoreboard.setSimulationActive(false);
                        ct.join(1000);
                        System.out.println("Final Score: " + scoreboard.getTotalRuns() + "/" + scoreboard.getWickets());
                        scoreboard.getCommentaryFeed().forEach(System.out::println);
                        break;
                    case "7":
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            }
        }
    }
}
