package edu.emmanuel.groupset;

import java.util.List;

public class GameStateMessage {
    private String gameId;
    private List<String> players;
    private List<Card> board;
    private boolean started;
    private String claimedBy;
    private long claimExpiresAt;
    private String lastAction;

    public GameStateMessage() {
    }

    public GameStateMessage(String gameId, List<String> players) {
        this.gameId = gameId;
        this.players = players;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public List<Card> getBoard() {
        return board;
    }

    public void setBoard(List<Card> board) {
        this.board = board;
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public String getClaimedBy() {
        return claimedBy;
    }

    public void setClaimedBy(String claimedBy) {
        this.claimedBy = claimedBy;
    }

    public long getClaimExpiresAt() {
        return claimExpiresAt;
    }

    public void setClaimExpiresAt(long claimExpiresAt) {
        this.claimExpiresAt = claimExpiresAt;
    }

    public String getLastAction() {
        return lastAction;
    }

    public void setLastAction(String lastAction) {
        this.lastAction = lastAction;
    }
}
