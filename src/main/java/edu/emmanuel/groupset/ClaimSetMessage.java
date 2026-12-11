package edu.emmanuel.groupset;

public class ClaimSetMessage {
    private String gameId;

    public ClaimSetMessage() {
    }

    public ClaimSetMessage(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
