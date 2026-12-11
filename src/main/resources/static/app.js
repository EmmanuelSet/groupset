const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/game-websocket',
    reconnectDelay: 5000
});

const CREATE_GAME_TIMEOUT_MS = 10000;

let pendingCreateGameName = null;
let createGameRequestPending = false;
let createGameTimeoutId = null;
let pendingJoinGame = null;
let currentGameTopic = null;
let gameSubscription = null;
let createGameSubscription = null;
let joinResultSubscription = null;
let isGameCreator = false;
let currentGameId = null;
let hasConnectedBefore = false;
let connectionLost = false;
let lostActiveGame = false;
let joinInFlight = false;
// Tracks whether the status banner currently shows a join failure, so retrying a join
// clears that stale message without disturbing create-game or connection errors.
let joinErrorInStatus = false;

stompClient.onConnect = (frame) => {
    const wasRecovering = connectionLost || hasConnectedBefore;
    const hadPendingCreate = pendingCreateGameName !== null;
    const hadPendingJoin = pendingJoinGame !== null;
    setConnected(true);
    joinInFlight = false;
    $("#join-game-submit").prop("disabled", false);
    console.log('Connected: ' + frame);
    ensureUserSubscriptions();

    // Never resend interrupted actions after an unexpected disconnect.
    if (wasRecovering && (hadPendingCreate || hadPendingJoin)) {
        pendingCreateGameName = null;
        pendingJoinGame = null;
    }

    if (wasRecovering && connectionLost) {
        const message = lostActiveGame
            ? "Reconnected. Your previous game session was lost; create or join a new game."
            : "Reconnected. You can create or join a game.";
        showConnectionAlert(message, "success", false);
    }
    else {
        clearConnectionAlert();
    }

    // Only send queued actions from the initial connection attempt.
    if (!wasRecovering) {
        if (pendingCreateGameName !== null) {
            const name = pendingCreateGameName;
            pendingCreateGameName = null;
            sendCreateGame(name);
        }
        if (pendingJoinGame) {
            const request = pendingJoinGame;
            pendingJoinGame = null;
            sendJoinGame(request);
        }
    }

    hasConnectedBefore = true;
    connectionLost = false;
    lostActiveGame = false;
};

stompClient.onWebSocketError = (error) => {
    console.error('Error with websocket', error);
    if (createGameRequestPending) {
        failCreateGame("Could not create game. Please try again.");
    }
    if (!stompClient.connected && !connectionLost) {
        // Initial connect failures are handled by disconnect/close handlers.
        if (hasConnectedBefore) {
            showConnectionAlert("Connection problem. Reconnecting...", "warning", true);
        }
    }
};

stompClient.onStompError = (frame) => {
    console.error('Broker reported error: ' + frame.headers['message']);
    console.error('Additional details: ' + frame.body);
    if (createGameRequestPending) {
        failCreateGame("Could not create game. Please try again.");
    }
};

stompClient.onWebSocketClose = () => {
    handleUnexpectedDisconnect();
};

stompClient.onDisconnect = () => {
    handleUnexpectedDisconnect();
    console.log('Disconnected');
};

function handleUnexpectedDisconnect() {
    if (connectionLost) {
        setConnected(false);
        // Preserve the original disconnect message (it may include session-loss context).
        if ($("#connection-alert").is(":visible")) {
            $("#retry-connection").show();
        }
        else {
            showConnectionAlert("Connection lost. Reconnecting...", "warning", true);
        }
        return;
    }

    // Initial connection attempt failed or was interrupted before a successful connect.
    if (!hasConnectedBefore) {
        const wasCreatingGame = createGameRequestPending;
        setConnected(false);
        if (stompClient.active) {
            showConnectionAlert("Unable to connect. Retrying...", "warning", true);
        }
        if (wasCreatingGame) {
            failCreateGame("Connection lost. Please try again.");
        }
        return;
    }

    const wasInGame = Boolean(currentGameId);
    const wasCreatingGame = createGameRequestPending;
    lostActiveGame = wasInGame;
    connectionLost = true;
    pendingCreateGameName = null;
    pendingJoinGame = null;
    joinInFlight = false;
    $("#join-game-submit").prop("disabled", false);
    resetGame();
    $("#join-game-modal").modal("hide");
    setConnected(false);

    const message = wasInGame
        ? "Connection lost. Lobby information was cleared because the previous game session can't be restored. Reconnecting..."
        : "Connection lost. Reconnecting...";
    showConnectionAlert(message, "warning", true);
    if (wasCreatingGame) {
        showGameStatus("Connection lost. Please try again.", false);
    }
}

function setConnected(connected) {
    const status = $("#websocket-status");
    if (connected) {
        status.text("Connected");
        status.removeClass("label-default label-warning").addClass("label-success");
    }
    else if (connectionLost || (hasConnectedBefore && stompClient.active)) {
        status.text("Reconnecting...");
        status.removeClass("label-default label-success").addClass("label-warning");
    }
    else {
        status.text("Disconnected");
        status.removeClass("label-success label-warning").addClass("label-default");
    }
}

function showConnectionAlert(message, type, showRetry) {
    const alert = $("#connection-alert");
    alert.removeClass("alert-warning alert-success alert-info alert-danger")
        .addClass("alert-" + type);
    $("#connection-alert-message").text(message);
    $("#retry-connection").toggle(Boolean(showRetry));
    alert.show();
}

function clearConnectionAlert() {
    $("#connection-alert-message").text("");
    $("#retry-connection").hide();
    $("#connection-alert").hide();
}

function showGameStatus(message, success) {
    const status = $("#game-status");
    status.text(message);
    status.toggleClass("label-success", success);
    status.toggleClass("label-danger", !success);
    status.show();
}

function ensureUserSubscriptions() {
    // A reconnect creates a new STOMP session, so refresh user-queue subscriptions.
    if (createGameSubscription) {
        try {
            createGameSubscription.unsubscribe();
        }
        catch (error) {
            console.warn('Failed to unsubscribe from game-created queue', error);
        }
        createGameSubscription = null;
    }
    if (joinResultSubscription) {
        try {
            joinResultSubscription.unsubscribe();
        }
        catch (error) {
            console.warn('Failed to unsubscribe from join-game-result queue', error);
        }
        joinResultSubscription = null;
    }

    createGameSubscription = stompClient.subscribe('/user/queue/game-created', (response) => {
        const game = JSON.parse(response.body);
        completeCreateGame();
        isGameCreator = true;
        currentGameId = game.gameId;
        showGameStatus("Joined game " + game.gameId, true);
        showGame(game);
    });
    joinResultSubscription = stompClient.subscribe('/user/queue/join-game-result', (response) => {
        joinInFlight = false;
        $("#join-game-submit").prop("disabled", false);
        const result = JSON.parse(response.body);
        if (result.success) {
            isGameCreator = false;
            currentGameId = result.gameId;
            clearJoinError();
            showGameStatus("Joined game " + result.gameId, true);
            showGame(result);
            $("#join-game-modal").modal("hide");
        }
        else {
            const message = getJoinErrorMessage(result.message);
            showJoinError(message);
            // The modal may already be closed or closing when a queued join completes; then the banner is the only visible place.
            // Bootstrap 3 drops the "in" class as soon as the hide animation starts, unlike :visible.
            if (!$("#join-game-modal").hasClass("in")) {
                showJoinErrorStatus(message);
            }
        }
    });
}
}

function showJoinErrorStatus(message) {
    showGameStatus(message, false);
    joinErrorInStatus = true;
}

function clearJoinErrorStatus() {
    if (!joinErrorInStatus) {
        return;
    }
    joinErrorInStatus = false;
    $("#game-status").hide().text("").removeClass("label-danger label-success");
}

function showJoinError(message) {
    $("#join-game-error").text(message).show();
}

function clearJoinError() {
    $("#join-game-error").hide().text("");
}

function sanitizeGameCode(value) {
    return (value || "").replace(/\D/g, "").slice(0, 4);
}

function updateJoinGameSubmitState() {
    const code = sanitizeGameCode($("#game-code").val());
    $("#join-game-submit").prop("disabled", code.length !== 4);
function getJoinErrorMessage(message) {
    switch (message) {
        case "Game ID is required.":
        case "Enter a game ID.":
            return "Enter the game code shown by the host.";
        case "Game not found.":
            return "Game not found. Check the game code and try again.";
        case "You have already joined this game.":
            return "You're already in this game. If the lobby is not shown, refresh the page.";
        case "This game is not accepting players.":
            return "This game is not accepting new players. Ask the host for another game code.";
        default:
            return message || "Could not join the game. Check the game code and try again.";
    }
}

function showNameError(message) {
    $("#name-error").text(message).show();
}

function clearNameError() {
    $("#name-error").hide().text("");
}

function getValidatedPlayerName() {
    const name = $("#name").val().trim();
    if (!name) {
        showNameError("Enter your name.");
        return null;
    }
    clearNameError();
    return name;
}

function showGame(game) {
    $("#welcome-panel").hide();
    $("#game-id").text(game.gameId);
    $("#lobby-panel").show();
    updatePlayerList(game.players);
    $("#start-game").prop("disabled", false).toggle(isGameCreator);
    subscribeToGame(game.topic);
}
function showGameBoard(){
    $("#welcome-panel").hide();
    $("#lobby-panel").hide();
    $("#game-panel").show();
}

function subscribeToGame(topic) {
    if (!topic || currentGameTopic === topic) {
        return;
    }
    if (gameSubscription) {
        gameSubscription.unsubscribe();
        gameSubscription = null;
    }
    currentGameTopic = topic;
    gameSubscription = stompClient.subscribe(topic, (message) => {
        if (currentGameTopic !== topic) {
            return;
        }
        updateGameState(JSON.parse(message.body));
    });
}

function updateGameState(state) {
    $("#game-id").text(state.gameId);
    $("#lobby-panel").show();
    updatePlayerList(state.players);
}

function updatePlayerList(players) {
    const list = $("#player-list");
    list.empty();
    (players || []).forEach((player) => {
        list.append($("<li>").text(player));
    });
}

function resetGame() {
    completeCreateGame();
    if (gameSubscription) {
        try {
            gameSubscription.unsubscribe();
        }
        catch (error) {
            console.warn('Failed to unsubscribe from game topic', error);
        }
    }
    currentGameTopic = null;
    gameSubscription = null;
    isGameCreator = false;
    currentGameId = null;
    joinErrorInStatus = false;
    $("#game-status").hide().text("");
    $("#welcome-panel").show();
    $("#lobby-panel").hide();
    $("#game-panel").hide();
    $("#card-grid").empty();
    $("#game-id").text("");
    $("#player-list").empty();
    $("#start-game").prop("disabled", false).hide();
}

function connect() {
    if (stompClient.connected || stompClient.active) {
        setConnected(stompClient.connected);
        if (!stompClient.connected) {
            showConnectionAlert("Reconnecting...", "warning", true);
        }
        return;
    }
    showConnectionAlert("Connecting...", "info", false);
    stompClient.activate();
}

function beginCreateGame() {
    createGameRequestPending = true;
    $("#create-game").prop("disabled", true).text("Creating Game...");
    createGameTimeoutId = window.setTimeout(() => {
        createGameTimeoutId = null;
        failCreateGame("Game creation timed out. Please try again.");
    }, CREATE_GAME_TIMEOUT_MS);
}

function completeCreateGame() {
    if (createGameTimeoutId !== null) {
        window.clearTimeout(createGameTimeoutId);
        createGameTimeoutId = null;
    }
    // Clear any queued request so a reconnect cannot replay a failed attempt.
    pendingCreateGameName = null;
    createGameRequestPending = false;
    $("#create-game").prop("disabled", false).text("Create Game");
}

function failCreateGame(message) {
    if (!createGameRequestPending) {
        return;
    }
    completeCreateGame();
    showGameStatus(message, false);
}

function sendCreateGame(name) {
    stompClient.publish({
        destination: "/app/create-game",
        body: JSON.stringify({'name': name})
    });
}

function createGame() {
    const name = getValidatedPlayerName();
    if (!name) {
        return;
    }
    if (createGameRequestPending) {
        return;
    }
    beginCreateGame();
    if (stompClient.connected) {
        sendCreateGame(name);
        return;
    }
    pendingCreateGameName = name;
    connect();
}

function sendJoinGame(request) {
    stompClient.publish({
        destination: "/app/join-game",
        body: JSON.stringify(request)
    });
}

function startGame() {
    if (!currentGameId || !stompClient.connected) {
        return;
    }
    stompClient.publish({
        destination: "/app/start-game",
        body: JSON.stringify({'gameId': currentGameId})
    });
    $("#start-game").prop("disabled", true).hide();
}

function joinGame() {
    clearJoinError();
    if (joinInFlight) {
        return;
    }
    const name = getValidatedPlayerName();
    if (!name) {
        return;
    }
    const request = {
        gameId: sanitizeGameCode($("#game-code").val()),
        name: name
    };
    if (!request.gameId) {
        showJoinError(getJoinErrorMessage("Enter a game ID."));
        return;
    }
    if (stompClient.connected) {
        joinInFlight = true;
        $("#join-game-submit").prop("disabled", true);
        sendJoinGame(request);
        return;
    }
    pendingJoinGame = request;
    $("#join-game-submit").prop("disabled", true);
    connect();
}

$(function () {
    $("form").on('submit', (e) => e.preventDefault());
    setConnected(false);
    updateJoinGameSubmitState();
    $( "#game-code" ).on('input', () => clearJoinError());
    $( "#name" ).on('input', () => clearNameError());
    // Strip non-digits on both typing and pasting so the field stays a 4-digit code.
    $( "#game-code" ).on('input', () => {
        const sanitized = sanitizeGameCode($("#game-code").val());
        if ($("#game-code").val() !== sanitized) {
            $("#game-code").val(sanitized);
        }
        updateJoinGameSubmitState();
    });
    $( "#join-game-modal" ).on('show.bs.modal', () => {
        $("#game-code").val("");
        updateJoinGameSubmitState();
    });
    $( "#join-game" ).click(() => {
        const name = getValidatedPlayerName();
        if (!name) {
            return;
        }
        clearJoinError();
        clearJoinErrorStatus();
        $("#join-game-modal").modal("show");
    });
    $( "#join-game-submit" ).click(() => joinGame());
    $( "#create-game" ).click(() => createGame());
    $( "#start-game" ).click(() => startGame());
    $( "#retry-connection" ).click(() => {
        showConnectionAlert("Retrying connection...", "warning", true);
        if (stompClient.active && !stompClient.connected) {
            // STOMP reconnect is already scheduled; force an immediate retry attempt.
            stompClient.deactivate().finally(() => {
                if (!stompClient.connected && !stompClient.active) {
                    stompClient.activate();
                }
            });
            return;
        }
        connect();
    });
});
