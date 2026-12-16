package com.arena;

import com.arena.exception.BudgetExceededException;
import com.arena.exception.SquadFullException;
import com.arena.match.EventParser;
import com.arena.match.MatchEvent;
import com.arena.player.AllRounder;
import com.arena.player.CaptainAllRounder;
import com.arena.player.Participant;
import com.arena.player.Player;
import com.arena.player.PlayerRole;
import com.arena.player.SquadManager;
import com.arena.stats.Rankable;
import com.arena.stats.TournamentMatrix;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Member 5 (M5 - TLO 5.2): JUnit 5 Unit Tests covering Enum (values/valueOf), Wrapper classes,
 * Abstract Multilevel Inheritance, Interface default/static/private methods, Exceptions, Recursion & String Parsing.
 */
public class ArenaTournamentTest {

    @Test
    void testEventParserSampleInput() {
        MatchEvent event = EventParser.parse("SIX|VIRAT_K|OVER_18");
        assertEquals("SIX", event.getEventType());
        assertEquals("VIRAT K", event.getPlayerName());
        assertEquals("OVER_18", event.getOverLabel());
        assertEquals(6, event.getRunsAwarded());
        assertFalse(event.isWicket());
    }

    @Test
    void testMultilevelAbstractHierarchyAndInterfaceMethods() {
        Participant batsman = new Player("Rohit S", PlayerRole.BATSMAN, 50, 0, 10.0);
        Participant ar = new AllRounder("Hardik P", 50, 1, 12.0, 1);
        Participant cap = new CaptainAllRounder("Virat K", 50, 1, 14.0, 1, 25.0);

        assertEquals(50.0, batsman.calculateMVPScore(), 0.01);
        assertTrue(ar.calculateMVPScore() > batsman.calculateMVPScore());
        assertEquals(ar.calculateMVPScore() + 25.0, cap.calculateMVPScore(), 0.01);
        assertEquals("50.00 pts", Rankable.formatScore(batsman.calculateMVPScore()));
        assertTrue(cap.getFormattedRankBadge().contains("CaptainAllRounder"));
    }

    @Test
    void testEnumValuesAndValueOf() {
        PlayerRole[] roles = PlayerRole.values();
        assertEquals(4, roles.length);
        assertEquals(PlayerRole.IGL, PlayerRole.valueOf("IGL"));
    }

    @Test
    void testSquadFullException() throws Exception {
        SquadManager manager = new SquadManager(1, 100.0);
        manager.addPlayer(new Player("Player 1", PlayerRole.BATSMAN, 30, 0, 10.0));
        assertThrows(SquadFullException.class, () ->
            manager.addPlayer(new Player("Player 2", PlayerRole.BOWLER, 5, 2, 10.0))
        );
    }

    @Test
    void testBudgetExceededException() {
        SquadManager manager = new SquadManager(5, 15.0);
        assertThrows(BudgetExceededException.class, () ->
            manager.addPlayer(new Player("Expensive Star", PlayerRole.IGL, 80, 1, 20.0))
        );
    }

    @Test
    void testRemovePlayerRefundsBudget() throws Exception {
        SquadManager manager = new SquadManager(5, 50.0);
        manager.addPlayer(new Player("Virat K", PlayerRole.BATSMAN, 84, 0, 14.0));
        assertTrue(manager.removePlayer("virat k"));
        assertEquals(0, manager.getSquadSize());
        assertEquals(0.0, manager.getSpentBudget(), 0.01);
    }

    @Test
    void testRecursiveKnockoutRoundsAndCopyConstructor() {
        TournamentMatrix original = new TournamentMatrix();
        TournamentMatrix copy = new TournamentMatrix(original);
        List<TournamentMatrix.BracketMatch> history = new ArrayList<>();
        List<String> callStack = new ArrayList<>();
        String champion = copy.runKnockoutRounds(Arrays.asList(copy.getTeams()), 1, history, callStack);

        assertNotNull(champion);
        assertEquals(3, history.size());
        assertTrue(callStack.size() >= 3);
    }
}
