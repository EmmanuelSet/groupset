package edu.emmanuel.groupset;

import java.security.SecureRandom;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
class GameController {
    private static final Logger LOGGER = LoggerFactory.getLogger(GameController.class);
    private final SecureRandom random = new SecureRandom();
    private final GameInstanceManager gameInstanceManager;
    private final SimpMessagingTemplate messagingTemplate;

    GameController(GameInstanceManager gameInstanceManager, SimpMessagingTemplate messagingTemplate) {
        this.gameInstanceManager = gameInstanceManager;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/create-game")
    @SendToUser(value = "/queue/game-created", broadcast = false)
    public GameCreatedResponse createGame(CreateGameMessage message, @Header("simpSessionId") String sessionId) {
        String gameId = generateUniqueGameId();
        String creatorName = "";
        if (message != null && message.getName() != null) {
            creatorName = HtmlUtils.htmlEscape(message.getName().trim());
        }
        GameSession gameSession = new GameSession(gameId, creatorName, sessionId);
        gameSession.join(new Player(creatorName, sessionId));
        gameInstanceManager.addGame(gameSession);
        leavePreviousGame(sessionId, gameId);
        gameInstanceManager.bindSession(sessionId, gameSession);
        publishGameState(gameSession);
        logGameCreated(gameSession);
        return new GameCreatedResponse(gameId, gameSession.getTopic(), gameSession.getPlayerNames());
    }

    @MessageMapping("/join-game")
    @SendToUser(value = "/queue/join-game-result", broadcast = false)
    public JoinGameResponse joinGame(JoinGameMessage message, @Header("simpSessionId") String sessionId) {
        if (message == null || message.getGameId() == null || message.getGameId().isBlank()) {
            return new JoinGameResponse(false, "Game ID is required.", null, null, null);
        }
        String gameId = message.getGameId().trim();
        GameSession gameSession = gameInstanceManager.getGame(gameId);
        if (gameSession == null) {
            return new JoinGameResponse(false, "Game not found.", gameId, null, null);
        }
        String playerName = "";
        if (message.getName() != null) {
            playerName = HtmlUtils.htmlEscape(message.getName().trim());
        }
        GameSession.JoinResult result = gameSession.join(new Player(playerName, sessionId));
        if (result == GameSession.JoinResult.ADDED) {
            leavePreviousGame(sessionId, gameId);
            gameInstanceManager.bindSession(sessionId, gameSession);
            publishGameState(gameSession);
            LOGGER.info("Player joined game: id={}, player={}", gameId, playerName);
            return new JoinGameResponse(true, "Joined game " + gameId, gameId,
                    gameSession.getTopic(), gameSession.getPlayerNames());
        }
        if (result == GameSession.JoinResult.DUPLICATE_SESSION) {
            return new JoinGameResponse(false, "You have already joined this game.", gameId, null, null);
        }
        return new JoinGameResponse(false, "This game is not accepting players.", gameId, null, null);
    }

    @MessageMapping("/start-game")
    public void startGame(StartGameMessage message, @Header("simpSessionId") String sessionId) {
        if (message == null || message.getGameId() == null || message.getGameId().isBlank()) {
            return;
        }
        String gameId = message.getGameId().trim();
        GameSession gameSession = gameInstanceManager.getGame(gameId);
        if (gameSession == null || !gameSession.isCreator(sessionId)) {
            return;
        }
        gameSession.startGame();
        publishGameState(gameSession);
        LOGGER.info("Game started: id={}, creator={}", gameId, gameSession.getCreatorName());
    }

    @MessageMapping("/claim-set")
    @SendToUser(value = "/queue/claim-set-result", broadcast = false)
    public ClaimSetResponse claimSet(ClaimSetMessage message, @Header("simpSessionId") String sessionId) {
        if (message == null || message.getGameId() == null || message.getGameId().isBlank()) {
            return new ClaimSetResponse(false, "Game ID is required.", null, 0);
        }
        String gameId = message.getGameId().trim();
        GameSession gameSession = gameInstanceManager.getGame(gameId);
        if (gameSession == null) {
            return new ClaimSetResponse(false, "Game not found.", gameId, 0);
        }
        GameSession.ClaimResult result = gameSession.claim(sessionId);
        if (result.isSuccess()) {
            publishGameState(gameSession);
        }
        return new ClaimSetResponse(result.isSuccess(), result.getMessage(), gameId, result.getExpiresAt());
    }

    @MessageMapping("/submit-set")
    @SendToUser(value = "/queue/submit-set-result", broadcast = false)
    public SubmitSetResponse submitSet(SubmitSetMessage message, @Header("simpSessionId") String sessionId) {
        if (message == null || message.getGameId() == null || message.getGameId().isBlank()) {
            return new SubmitSetResponse(false, "Game ID is required.", null, false);
        }
        String gameId = message.getGameId().trim();
        GameSession gameSession = gameInstanceManager.getGame(gameId);
        if (gameSession == null) {
            return new SubmitSetResponse(false, "Game not found.", gameId, false);
        }
        GameSession.SubmitResult result = gameSession.submitSet(sessionId, message.getCardIndexes());
        publishGameState(gameSession);
        return new SubmitSetResponse(result.isSuccess(), result.getMessage(), gameId, result.isSetFound());
    }

    private void leavePreviousGame(String sessionId, String newGameId) {
        GameSession previousGame = gameInstanceManager.getGameForSession(sessionId);
        if (previousGame != null && !previousGame.getGameId().equals(newGameId)) {
            gameInstanceManager.removePlayerFromCurrentGame(sessionId);
            publishGameState(previousGame);
        }
    }

    private void publishGameState(GameSession gameSession) {
        messagingTemplate.convertAndSend(gameSession.getTopic(), gameSession.snapshot());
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
