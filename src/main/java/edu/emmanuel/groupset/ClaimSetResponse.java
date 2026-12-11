package edu.emmanuel.groupset;

public class ClaimSetResponse {
    private boolean success;
    private String message;
    private String gameId;
    private long expiresAt;

    public ClaimSetResponse() {
    }

    public ClaimSetResponse(boolean success, String message, String gameId, long expiresAt) {
        this.success = success;
        this.message = message;
        this.gameId = gameId;
        this.expiresAt = expiresAt;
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

    public long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }
}
