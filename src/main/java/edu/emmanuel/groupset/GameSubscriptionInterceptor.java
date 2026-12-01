package edu.emmanuel.groupset;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Component
class GameSubscriptionInterceptor implements ChannelInterceptor {
    private static final String GAME_TOPIC_PREFIX = "/topic/game/";

    private final GameInstanceManager gameInstanceManager;

    GameSubscriptionInterceptor(GameInstanceManager gameInstanceManager) {
        this.gameInstanceManager = gameInstanceManager;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (destination != null && destination.startsWith(GAME_TOPIC_PREFIX)) {
                authorizeGameSubscription(accessor, destination);
            }
        }
        return message;
    }

    private void authorizeGameSubscription(StompHeaderAccessor accessor, String destination) {
        String gameId = destination.substring(GAME_TOPIC_PREFIX.length());
        GameSession gameSession = gameInstanceManager.getGame(gameId);
        String sessionId = accessor.getSessionId();
        if (gameSession == null || sessionId == null || !gameSession.hasPlayerSession(sessionId)) {
            throw new MessagingException("Not authorized to subscribe to " + destination);
        }
    }
}
