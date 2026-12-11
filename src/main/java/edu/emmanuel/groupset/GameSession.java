package edu.emmanuel.groupset;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameSession {
    private static final long CLAIM_WINDOW_MS = 3000L;

    private final String gameId;
    private final String creatorName;
    private final String creatorSessionId;
    private volatile boolean acceptingPlayers = true;
    private final List<Player> players = new CopyOnWriteArrayList<>();
    private final GameState gameState = new GameState();
    private volatile boolean started = false;
    private volatile String claimedBySessionId;
    private volatile long claimExpiresAt;
    private volatile String lastAction = "";

    public GameSession(String gameId, String creatorName, String creatorSessionId) {
        this.gameId = gameId;
        this.creatorName = creatorName;
        this.creatorSessionId = creatorSessionId;
    }

    public String getGameId() {
        return gameId;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public boolean isAcceptingPlayers() {
        return acceptingPlayers;
    }

    public void setAcceptingPlayers(boolean acceptingPlayers) {
        this.acceptingPlayers = acceptingPlayers;
    }

    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    public List<String> getPlayerNames() {
        return players.stream().map(Player::getName).toList();
    }

    public String getTopic() {
        return "/topic/game/" + gameId;
    }

    public boolean hasPlayerSession(String sessionId) {
        return players.stream()
                .anyMatch(player -> Objects.equals(player.getSessionId(), sessionId));
    }

    public boolean isCreator(String sessionId) {
        return Objects.equals(creatorSessionId, sessionId) && hasPlayerSession(sessionId);
    }

    public synchronized boolean removePlayer(String sessionId) {
        clearClaimForSession(sessionId);
        return players.removeIf(player -> Objects.equals(player.getSessionId(), sessionId));
    }

    /**
     * Atomically adds a player if the game is accepting players and the player's session has not already joined.
     */
    public synchronized JoinResult join(Player player) {
        if (!acceptingPlayers) {
            return JoinResult.NOT_ACCEPTING;
        }
        boolean alreadyJoined = players.stream()
                .anyMatch(existing -> Objects.equals(existing.getSessionId(), player.getSessionId()));
        if (alreadyJoined) {
            return JoinResult.DUPLICATE_SESSION;
        }
        players.add(player);
        return JoinResult.ADDED;
    }

    public enum JoinResult {
        ADDED,
        NOT_ACCEPTING,
        DUPLICATE_SESSION
    }

    public boolean isStarted() {
        return started;
    }

    public String getClaimedBySessionId() {
        return claimedBySessionId;
    }

    public long getClaimExpiresAt() {
        return claimExpiresAt;
    }

    public String getLastAction() {
        return lastAction;
    }

    public GameState getGameState() {
        return gameState;
    }

    public synchronized void startGame() {
        if (started) {
            return;
        }
        gameState.startGame();
        started = true;
        acceptingPlayers = false;
        lastAction = "Game started.";
    }

    public synchronized ClaimResult claim(String sessionId) {
        clearExpiredClaim();
        if (!started) {
            return new ClaimResult(false, "Game has not started yet.", 0);
        }
        if (!hasPlayerSession(sessionId)) {
            return new ClaimResult(false, "You are not in this game.", 0);
        }
        if (claimedBySessionId != null && !Objects.equals(claimedBySessionId, sessionId)) {
            return new ClaimResult(false, "Another player is already claiming a set.", claimExpiresAt);
        }
        claimedBySessionId = sessionId;
        claimExpiresAt = System.currentTimeMillis() + CLAIM_WINDOW_MS;
        return new ClaimResult(true, "Claim accepted.", claimExpiresAt);
    }

    public synchronized SubmitResult submitSet(String sessionId, List<Integer> cardIndexes) {
        clearExpiredClaim();
        if (!started) {
            return new SubmitResult(false, "Game has not started yet.", false);
        }
        if (!hasPlayerSession(sessionId)) {
            return new SubmitResult(false, "You are not in this game.", false);
        }
        if (!Objects.equals(claimedBySessionId, sessionId)) {
            return new SubmitResult(false, "You do not have an active claim.", false);
        }
        if (cardIndexes == null || cardIndexes.size() != 3) {
            clearClaim();
            lastAction = playerNameForSession(sessionId) + " submitted an invalid selection.";
            return new SubmitResult(false, "Select exactly 3 cards.", false);
        }
        if (cardIndexes.stream().anyMatch(Objects::isNull)) {
            clearClaim();
            lastAction = playerNameForSession(sessionId) + " submitted an invalid selection.";
            return new SubmitResult(false, "Invalid card selection.", false);
        }
        if (cardIndexes.stream().distinct().count() != 3) {
            clearClaim();
            lastAction = playerNameForSession(sessionId) + " submitted duplicate cards.";
            return new SubmitResult(false, "Cards must be distinct.", false);
        }

        List<Card> board = gameState.getTable();
        for (Integer index : cardIndexes) {
            if (index < 0 || index >= board.size()) {
                clearClaim();
                lastAction = playerNameForSession(sessionId) + " submitted an invalid card.";
                return new SubmitResult(false, "Selected card is not on the board.", false);
            }
        }

        Card a = board.get(cardIndexes.get(0));
        Card b = board.get(cardIndexes.get(1));
        Card c = board.get(cardIndexes.get(2));
        boolean isSet = gameState.checkSet(a, b, c);
        if (isSet) {
            gameState.removeAndReplaceSet(a, b, c);
            Player player = getPlayerBySession(sessionId);
            if (player != null) {
                player.setScore(player.getScore() + 1);
            }
            lastAction = playerNameForSession(sessionId) + " found a Set!";
            clearClaim();
            return new SubmitResult(true, "Set found.", true);
        }

        lastAction = playerNameForSession(sessionId) + " selected cards that are not a Set.";
        clearClaim();
        return new SubmitResult(true, "Not a Set.", false);
    }

    public synchronized void clearExpiredClaim() {
        if (claimedBySessionId != null && claimExpiresAt > 0 && System.currentTimeMillis() > claimExpiresAt) {
            lastAction = playerNameForSession(claimedBySessionId) + "'s claim expired.";
            clearClaim();
        }
    }

    public synchronized void clearClaimForSession(String sessionId) {
        if (Objects.equals(claimedBySessionId, sessionId)) {
            clearClaim();
        }
    }

    private void clearClaim() {
        claimedBySessionId = null;
        claimExpiresAt = 0;
    }

    public synchronized GameStateMessage snapshot() {
        clearExpiredClaim();
        GameStateMessage state = new GameStateMessage(gameId, getPlayerNames());
        state.setBoard(gameState.getTable());
        state.setStarted(started);
        state.setClaimedBy(playerNameForSession(claimedBySessionId));
        state.setClaimExpiresAt(claimExpiresAt);
        state.setLastAction(lastAction);
        return state;
    }

    private Player getPlayerBySession(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        for (Player player : players) {
            if (Objects.equals(player.getSessionId(), sessionId)) {
                return player;
            }
        }
        return null;
    }

    private String playerNameForSession(String sessionId) {
        Player player = getPlayerBySession(sessionId);
        return player == null ? null : player.getName();
    }

    public static class ClaimResult {
        private final boolean success;
        private final String message;
        private final long expiresAt;

        public ClaimResult(boolean success, String message, long expiresAt) {
            this.success = success;
            this.message = message;
            this.expiresAt = expiresAt;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public long getExpiresAt() {
            return expiresAt;
        }
    }

    public static class SubmitResult {
        private final boolean success;
        private final String message;
        private final boolean setFound;

        public SubmitResult(boolean success, String message, boolean setFound) {
            this.success = success;
            this.message = message;
            this.setFound = setFound;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public boolean isSetFound() {
            return setFound;
        }
    }
}
