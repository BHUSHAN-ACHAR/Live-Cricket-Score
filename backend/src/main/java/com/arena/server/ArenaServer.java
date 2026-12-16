package com.arena.server;

import com.arena.exception.BudgetExceededException;
import com.arena.exception.SquadFullException;
import com.arena.match.CommentaryThread;
import com.arena.match.EventParser;
import com.arena.match.LiveScoreboard;
import com.arena.match.MatchEvent;
import com.arena.match.MatchSimulatorThread;
import com.arena.player.AllRounder;
import com.arena.player.CaptainAllRounder;
import com.arena.player.Player;
import com.arena.player.PlayerRole;
import com.arena.player.SquadManager;
import com.arena.stats.TournamentMatrix;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight zero-dependency Java HTTP Backend (com.sun.net.httpserver.HttpServer)
 * Connects the Java OOP/Threading backend directly to the HTML/CSS/JS frontend.
 */
public class ArenaServer {
    private final LiveScoreboard scoreboard;
    private final SquadManager squadManager;
    private final TournamentMatrix matrix;
    private final Path frontendDir;

    public ArenaServer(LiveScoreboard scoreboard, SquadManager squadManager, TournamentMatrix matrix, Path frontendDir) {
        this.scoreboard = scoreboard;
        this.squadManager = squadManager;
        this.matrix = matrix;
        this.frontendDir = frontendDir;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/live", this::handleLive);
        server.createContext("/api/event", this::handleManualEvent);
        server.createContext("/api/simulation/start", this::handleStartSimulation);
        server.createContext("/api/squad", this::handleSquad);
        server.createContext("/api/matrix", this::handleMatrix);
        server.createContext("/api/knockout", this::handleKnockout);
        server.createContext("/", this::handleStatic);

        server.setExecutor(null);
        server.start();
        System.out.println("==========================================================");
        System.out.println(" Team 06 | " + TournamentMatrix.TOURNAMENT_NAME);
        System.out.println(" Serving Frontend from: " + frontendDir);
        System.out.println(" Open in browser: http://localhost:" + port);
        System.out.println("==========================================================");
    }

    private void handleLive(HttpExchange exchange) throws IOException {
        StringBuilder feedJson = new StringBuilder("[");
        List<String> feed = scoreboard.getCommentaryFeed();
        for (int i = 0; i < feed.size(); i++) {
            if (i > 0) feedJson.append(",");
            feedJson.append("\"").append(escapeJson(feed.get(i))).append("\"");
        }
        feedJson.append("]");

        String json = String.format(
            "{\"runs\":%d,\"wickets\":%d,\"overs\":\"%s\",\"runRate\":%.2f,\"active\":%b,\"threadStatus\":\"%s\",\"commentary\":%s}",
            scoreboard.getTotalRuns(),
            scoreboard.getWickets(),
            scoreboard.getOversFormatted(),
            scoreboard.getRunRate(),
            scoreboard.isSimulationActive(),
            escapeJson(scoreboard.getLastThreadActivity()),
            feedJson
        );
        sendJson(exchange, 200, json);
    }

    private void handleManualEvent(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            handleCorsPreflight(exchange);
            return;
        }
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            return;
        }
        try {
            String body = readBody(exchange);
            Map<String, String> params = parseSimpleJson(body);
            String raw = params.getOrDefault("rawEvent", "");
            MatchEvent event = EventParser.parse(raw);
            scoreboard.publishEvent(raw, "ManualAPI");
            scoreboard.addCommentary(EventParser.formatCommentary(event));
            sendJson(exchange, 200, "{\"status\":\"ok\",\"parsed\":\"" + escapeJson(EventParser.formatCommentary(event)) + "\"}");
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, "{\"error\":\"" + escapeJson(ex.getMessage()) + "\"}");
        } finally {
            System.out.println("[Audit-Finally] /api/event request processed.");
        }
    }

    private void handleStartSimulation(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            handleCorsPreflight(exchange);
            return;
        }
        if (scoreboard.isSimulationActive()) {
            sendJson(exchange, 200, "{\"status\":\"already_running\"}");
            return;
        }
        scoreboard.setSimulationActive(true);

        new Thread(() -> {
            CommentaryThread commentaryThread = new CommentaryThread(scoreboard);
            MatchSimulatorThread sim1 = new MatchSimulatorThread(
                "MatchSimulatorThread-1", scoreboard, 4, new String[]{"VIRAT_K", "ROHIT_S", "KL_RAHUL"}
            );
            MatchSimulatorThread sim2 = new MatchSimulatorThread(
                "MatchSimulatorThread-2", scoreboard, 4, new String[]{"HARDIK_P", "JADEJA_R", "SURYA_Y"}
            );

            commentaryThread.start();
            sim1.start();
            sim2.start();

            try {
                sim1.join();
                sim2.join();
                Thread.sleep(600);
                scoreboard.setSimulationActive(false);
                commentaryThread.join(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "SimulationCoordinator").start();

        sendJson(exchange, 200, "{\"status\":\"started\"}");
    }

    private void handleSquad(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("OPTIONS".equalsIgnoreCase(method)) {
            handleCorsPreflight(exchange);
            return;
        }

        if ("GET".equalsIgnoreCase(method)) {
            List<Player> ranked = squadManager.getRankedSquad();
            StringBuilder arr = new StringBuilder("[");
            for (int i = 0; i < ranked.size(); i++) {
                Player p = ranked.get(i);
                if (i > 0) arr.append(",");
                arr.append(String.format(
                    "{\"rank\":%d,\"name\":\"%s\",\"classType\":\"%s\",\"role\":\"%s\",\"category\":\"%s\",\"badge\":\"%s\",\"runs\":%d,\"wickets\":%d,\"price\":%.1f,\"mvpScore\":%.2f}",
                    i + 1, escapeJson(p.getName()), p.getClassType(), p.getRole().name(),
                    escapeJson(p.getCategorySummary()), escapeJson(p.getFormattedRankBadge()),
                    p.getRuns(), p.getWickets(), p.getPrice(), p.calculateMVPScore()
                ));
            }
            arr.append("]");

            String json = String.format(
                "{\"count\":%d,\"maxSize\":%d,\"spentBudget\":%.1f,\"maxBudget\":%.1f,\"players\":%s}",
                squadManager.getSquadSize(), squadManager.getMaxSquadSize(),
                squadManager.getSpentBudget(), squadManager.getMaxBudget(), arr
            );
            sendJson(exchange, 200, json);
            return;
        }

        if ("POST".equalsIgnoreCase(method)) {
            try {
                Map<String, String> data = parseSimpleJson(readBody(exchange));
                String name = data.getOrDefault("name", "").trim();
                String type = data.getOrDefault("classType", "Player");
                String roleStr = data.getOrDefault("role", "BATSMAN");
                int runs = Integer.parseInt(data.getOrDefault("runs", "0"));
                int wickets = Integer.parseInt(data.getOrDefault("wickets", "0"));
                double price = Double.parseDouble(data.getOrDefault("price", "0"));

                Player player;
                if ("CaptainAllRounder".equals(type)) {
                    player = new CaptainAllRounder(name, runs, wickets, price, 3, 25.0);
                } else if ("AllRounder".equals(type)) {
                    player = new AllRounder(name, runs, wickets, price, 2);
                } else {
                    player = new Player(name, PlayerRole.valueOf(roleStr), runs, wickets, price);
                }

                squadManager.addPlayer(player);
                sendJson(exchange, 201, "{\"status\":\"added\",\"mvpScore\":" + player.calculateMVPScore() + "}");
            } catch (SquadFullException | BudgetExceededException | IllegalArgumentException ex) {
                sendJson(exchange, 400, "{\"error\":\"" + escapeJson(ex.getMessage()) + "\"}");
            } finally {
                System.out.println("[Audit-Finally] Squad add transaction verified.");
            }
            return;
        }

        if ("DELETE".equalsIgnoreCase(method)) {
            try {
                Map<String, String> data = parseSimpleJson(readBody(exchange));
                String name = data.getOrDefault("name", "").trim();
                boolean removed = squadManager.removePlayer(name);
                if (removed) {
                    sendJson(exchange, 200, "{\"status\":\"removed\"}");
                } else {
                    sendJson(exchange, 404, "{\"error\":\"Player not found: " + escapeJson(name) + "\"}");
                }
            } catch (IllegalArgumentException ex) {
                sendJson(exchange, 400, "{\"error\":\"" + escapeJson(ex.getMessage()) + "\"}");
            } finally {
                System.out.println("[Audit-Finally] Squad remove transaction verified.");
            }
            return;
        }

        sendJson(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
    }

    private void handleMatrix(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            handleCorsPreflight(exchange);
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            try {
                Map<String, String> data = parseSimpleJson(readBody(exchange));
                int team = Integer.parseInt(data.get("team"));
                int round = Integer.parseInt(data.get("round"));
                int score = Integer.parseInt(data.get("score"));
                matrix.updateScore(team, round, score);
            } catch (Exception ex) {
                sendJson(exchange, 400, "{\"error\":\"" + escapeJson(ex.getMessage()) + "\"}");
                return;
            }
        }

        String[] teams = matrix.getTeams();
        int[][] scores = matrix.getScores();
        StringBuilder rows = new StringBuilder("[");
        for (int i = 0; i < teams.length; i++) {
            if (i > 0) rows.append(",");
            rows.append("{\"team\":\"").append(escapeJson(teams[i])).append("\",\"rounds\":")
                .append(Arrays.toString(scores[i])).append(",\"total\":")
                .append(matrix.getTeamTotal(i)).append("}");
        }
        rows.append("]");
        sendJson(exchange, 200, "{\"matrix\":" + rows + "}");
    }

    private void handleKnockout(HttpExchange exchange) throws IOException {
        List<TournamentMatrix.BracketMatch> history = new ArrayList<>();
        List<String> callStack = new ArrayList<>();
        String champion = matrix.runKnockoutRounds(Arrays.asList(matrix.getTeams()), 1, history, callStack);

        StringBuilder matchesJson = new StringBuilder("[");
        for (int i = 0; i < history.size(); i++) {
            if (i > 0) matchesJson.append(",");
            matchesJson.append(history.get(i).toJson());
        }
        matchesJson.append("]");

        StringBuilder stackJson = new StringBuilder("[");
        for (int i = 0; i < callStack.size(); i++) {
            if (i > 0) stackJson.append(",");
            stackJson.append("\"").append(escapeJson(callStack.get(i))).append("\"");
        }
        stackJson.append("]");

        sendJson(exchange, 200, String.format(
            "{\"champion\":\"%s\",\"matches\":%s,\"callStack\":%s}",
            escapeJson(champion), matchesJson, stackJson
        ));
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path)) path = "/index.html";

        Path target = frontendDir.resolve(path.substring(1)).normalize();
        if (!target.startsWith(frontendDir) || !Files.exists(target)) {
            byte[] notFound = "404 Not Found".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound);
            }
            return;
        }

        String contentType = "text/plain";
        if (path.endsWith(".html")) contentType = "text/html; charset=UTF-8";
        else if (path.endsWith(".css")) contentType = "text/css; charset=UTF-8";
        else if (path.endsWith(".js")) contentType = "application/javascript; charset=UTF-8";

        byte[] content = Files.readAllBytes(target);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private void handleCorsPreflight(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(204, -1);
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new HashMap<>();
        String cleaned = json.trim();
        if (cleaned.startsWith("{")) cleaned = cleaned.substring(1);
        if (cleaned.endsWith("}")) cleaned = cleaned.substring(0, cleaned.length() - 1);
        if (cleaned.isBlank()) return map;
        for (String pair : cleaned.split(",")) {
            String[] kv = pair.split(":", 2);
            if (kv.length == 2) {
                String k = kv[0].trim().replace("\"", "");
                String v = kv[1].trim().replace("\"", "");
                map.put(k, v);
            }
        }
        return map;
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
