package edu.emmanuel.groupset;

public class SubmitSetResponse {
    private boolean success;
    private String message;
    private String gameId;
    private boolean setFound;

    public SubmitSetResponse() {
    }

    public SubmitSetResponse(boolean success, String message, String gameId, boolean setFound) {
        this.success = success;
        this.message = message;
        this.gameId = gameId;
        this.setFound = setFound;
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

    public boolean isSetFound() {
        return setFound;
    }

    public void setSetFound(boolean setFound) {
        this.setFound = setFound;
    }
}
