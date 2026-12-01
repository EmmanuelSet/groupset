package edu.emmanuel.groupset;

public class GameCreatedResponse {
    private String gameId;

    public GameCreatedResponse() {
    }

    public GameCreatedResponse(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
