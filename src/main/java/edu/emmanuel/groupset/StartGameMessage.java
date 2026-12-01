package edu.emmanuel.groupset;

public class StartGameMessage {
    private String gameId;

    public StartGameMessage() {
    }

    public StartGameMessage(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
