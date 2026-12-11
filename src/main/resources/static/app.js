const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/game-websocket'
});

let pendingCreateGameName = null;
let pendingJoinGame = null;
let currentGameTopic = null;
let gameSubscription = null;
let isGameCreator = false;
let currentGameId = null;

stompClient.onConnect = (frame) => {
    setConnected(true);
    console.log('Connected: ' + frame);
    stompClient.subscribe('/user/queue/game-created', (response) => {
        const game = JSON.parse(response.body);
        isGameCreator = true;
        currentGameId = game.gameId;
        showGameStatus("Joined game " + game.gameId, true);
        showGame(game);
    });
    stompClient.subscribe('/user/queue/join-game-result', (response) => {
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
            showJoinError(result.message);
            showGameStatus(result.message, false);
        }
    });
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
};

stompClient.onWebSocketError = (error) => {
    console.error('Error with websocket', error);
};

stompClient.onStompError = (frame) => {
    console.error('Broker reported error: ' + frame.headers['message']);
    console.error('Additional details: ' + frame.body);
};

stompClient.onDisconnect = () => {
    setConnected(false);
    resetGame();
    console.log('Disconnected');
};

function setConnected(connected) {
    const status = $("#websocket-status");
    status.text(connected ? "Connected" : "Disconnected");
    status.toggleClass("label-success", connected);
    status.toggleClass("label-default", !connected);
}

function showGameStatus(message, success) {
    const status = $("#game-status");
    status.text(message);
    status.toggleClass("label-success", success);
    status.toggleClass("label-danger", !success);
    status.show();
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
    currentGameTopic = null;
    gameSubscription = null;
    isGameCreator = false;
    currentGameId = null;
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
    stompClient.activate();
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
    const name = getValidatedPlayerName();
    if (!name) {
        showJoinError("Enter your name.");
        return;
    }
    const request = {
        gameId: sanitizeGameCode($("#game-code").val()),
        name: name
    };
    if (!/^\d{4}$/.test(request.gameId)) {
        showJoinError("Enter a 4-digit game code.");
        return;
    }
    if (stompClient.connected) {
        sendJoinGame(request);
        return;
    }
    pendingJoinGame = request;
    connect();
}

$(function () {
    $("form").on('submit', (e) => e.preventDefault());
    setConnected(false);
    updateJoinGameSubmitState();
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
        $("#join-game-modal").modal("show");
    });
    $( "#join-game-submit" ).click(() => joinGame());
    $( "#create-game" ).click(() => createGame());
    $( "#start-game" ).click(() => startGame());
});
