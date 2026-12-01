package edu.emmanuel.groupset;

import java.security.SecureRandom;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
class GameController {
    private static final Logger LOGGER = LoggerFactory.getLogger(GameController.class);
    private final SecureRandom random = new SecureRandom();
    private final GameInstanceManager gameInstanceManager;

    GameController(GameInstanceManager gameInstanceManager) {
        this.gameInstanceManager = gameInstanceManager;
    }

    @MessageMapping("/create-game")
    @SendToUser("/queue/game-created")
    public GameCreatedResponse createGame(CreateGameMessage message) {
        String gameId = generateUniqueGameId();
        String creatorName = "";
        if (message != null && message.getName() != null) {
            creatorName = HtmlUtils.htmlEscape(message.getName());
        }
        GameSession gameSession = new GameSession(gameId, creatorName);
        gameInstanceManager.addGame(gameSession);
        logGameCreated(gameSession);
        return new GameCreatedResponse(gameSession.getGameId());
    }

    private void logGameCreated(GameSession gameSession) {
        String currentGames = gameInstanceManager.getAllGames().stream()
                .map(game -> game.getGameId() + " (creator=" + game.getCreatorName() + ")")
                .collect(Collectors.joining(", "));
        LOGGER.info("Game created: id={}, creator={}. Current games: [{}]",
                gameSession.getGameId(), gameSession.getCreatorName(), currentGames);
    }

    private String generateUniqueGameId() {
        String gameId;
        do {
            gameId = String.valueOf(1000 + random.nextInt(9000));
        } while (gameInstanceManager.hasGame(gameId));
        return gameId;
    }
}
