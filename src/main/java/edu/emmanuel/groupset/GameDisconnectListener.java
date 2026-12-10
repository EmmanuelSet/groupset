package edu.emmanuel.groupset;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
class GameDisconnectListener {
    private final GameInstanceManager gameInstanceManager;
    private final SimpMessagingTemplate messagingTemplate;

    GameDisconnectListener(GameInstanceManager gameInstanceManager, SimpMessagingTemplate messagingTemplate) {
        this.gameInstanceManager = gameInstanceManager;
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        GameSession gameSession = gameInstanceManager.removePlayerFromCurrentGame(event.getSessionId());
        if (gameSession != null) {
            GameStateMessage state = new GameStateMessage(gameSession.getGameId(), gameSession.getPlayerNames(),
                    gameSession.isStarted());
            messagingTemplate.convertAndSend(gameSession.getTopic(), state);
        }
    }
}
