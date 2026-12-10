package edu.emmanuel.groupset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameSessionTests {

    @Test
    void allowsOnlyOneClaimAfterGameStartsAndExpiresIt() {
        GameSession gameSession = new GameSession("1234", "Creator", "creator-session");
        gameSession.join(new Player("Creator", "creator-session"));
        gameSession.join(new Player("Player", "player-session"));

        assertEquals(-1, gameSession.claimSet("player-session", 10));
        assertTrue(gameSession.start("creator-session"));

        long claimId = gameSession.claimSet("player-session", 10);
        assertTrue(claimId > 0);
        assertTrue(gameSession.isClaimActive());
        assertEquals("Player", gameSession.getClaimingPlayerName());
        assertTrue(gameSession.getClaimTimeRemainingMillis(claimId) > 0);
        assertEquals(-1, gameSession.claimSet("creator-session", 10));

        assertTrue(gameSession.expireClaim(claimId));
        assertFalse(gameSession.isClaimActive());
        assertEquals(-1, gameSession.getClaimTimeRemainingMillis(claimId));
    }

    @Test
    void rejectsClaimsFromNonPlayersAndNonCreatorsCannotStart() {
        GameSession gameSession = new GameSession("1234", "Creator", "creator-session");
        gameSession.join(new Player("Creator", "creator-session"));
        gameSession.join(new Player("Player", "player-session"));

        assertFalse(gameSession.start("player-session"));
        assertEquals(-1, gameSession.claimSet("unknown-session", 10));
    }
}
