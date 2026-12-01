package edu.emmanuel.groupset;

import java.util.List;

public class JoinGameResponse {
    private boolean success;
    private String message;
    private String gameId;
    private String topic;
    private List<String> players;

    public JoinGameResponse() {
    }

    public JoinGameResponse(boolean success, String message, String gameId, String topic, List<String> players) {
        this.success = success;
        this.message = message;
        this.gameId = gameId;
        this.topic = topic;
        this.players = players;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }
}
