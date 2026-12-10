package edu.emmanuel.groupset;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
class GameController {
    private static final Logger LOGGER = LoggerFactory.getLogger(GameController.class);
    private static final int CLAIM_DURATION_SECONDS = 10;
    private final SecureRandom random = new SecureRandom();
    private final GameInstanceManager gameInstanceManager;
    private final SimpMessagingTemplate messagingTemplate;
    private final TaskScheduler taskScheduler;

    GameController(GameInstanceManager gameInstanceManager, SimpMessagingTemplate messagingTemplate,
                   TaskScheduler taskScheduler) {
        this.gameInstanceManager = gameInstanceManager;
        this.messagingTemplate = messagingTemplate;
        this.taskScheduler = taskScheduler;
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
        if (gameSession == null || !gameSession.start(sessionId)) {
            return;
        }
        publishGameState(gameSession);
        LOGGER.info("Game started: id={}, creator={}", gameId, gameSession.getCreatorName());
    }

    @MessageMapping("/claim-set")
    public void claimSet(ClaimSetMessage message, @Header("simpSessionId") String sessionId) {
        if (message == null || message.getGameId() == null || message.getGameId().isBlank()) {
            return;
        }
        GameSession gameSession = gameInstanceManager.getGameForSession(sessionId);
        if (gameSession == null || !gameSession.getGameId().equals(message.getGameId().trim())) {
            return;
        }
        long claimId = gameSession.claimSet(sessionId, CLAIM_DURATION_SECONDS);
        publishClaimState(gameSession, false);
        if (claimId != -1) {
            scheduleClaimExpiration(gameSession, claimId, CLAIM_DURATION_SECONDS * 1000L);
        }
    }

    private void scheduleClaimExpiration(GameSession gameSession, long claimId, long delayMillis) {
        taskScheduler.schedule(() -> expireClaim(gameSession, claimId), Instant.now().plusMillis(delayMillis));
    }

    private void expireClaim(GameSession gameSession, long claimId) {
        long remainingMillis = gameSession.getClaimTimeRemainingMillis(claimId);
        if (remainingMillis > 0) {
            scheduleClaimExpiration(gameSession, claimId, remainingMillis);
        } else {
            synchronized (gameSession) {
                if (gameSession.expireClaim(claimId)) {
                    publishClaimState(gameSession, true);
                }
            }
        }
    }

    private void publishClaimState(GameSession gameSession, boolean expired) {
        ClaimStateMessage state = new ClaimStateMessage(gameSession.getGameId(), gameSession.isClaimActive(),
                gameSession.getClaimingPlayerName(), CLAIM_DURATION_SECONDS, expired);
        messagingTemplate.convertAndSend(gameSession.getTopic(), state);
    }

    private void leavePreviousGame(String sessionId, String newGameId) {
        GameSession previousGame = gameInstanceManager.getGameForSession(sessionId);
        if (previousGame != null && !previousGame.getGameId().equals(newGameId)) {
            gameInstanceManager.removePlayerFromCurrentGame(sessionId);
            publishGameState(previousGame);
        }
    }

    private void publishGameState(GameSession gameSession) {
        GameStateMessage state = new GameStateMessage(gameSession.getGameId(), gameSession.getPlayerNames(),
                gameSession.isStarted());
        messagingTemplate.convertAndSend(gameSession.getTopic(), state);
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
