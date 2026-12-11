const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/game-websocket'
});

const CLAIM_WINDOW_MS = 3000;

let pendingCreateGame = false;
let pendingJoinGame = null;
let currentGameTopic = null;
let gameSubscription = null;
let isGameCreator = false;
let currentGameId = null;
let latestGameState = null;
let isClaimingSelection = false;
let selectedCardIndexes = [];
let claimDeadline = 0;
let claimTimerId = null;
let claimCountdownId = null;
let awaitingSetEvaluation = false;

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
    stompClient.subscribe('/user/queue/claim-set-result', (response) => {
        const result = JSON.parse(response.body);
        handleClaimResult(result);
    });
    stompClient.subscribe('/user/queue/submit-set-result', (response) => {
        const result = JSON.parse(response.body);
        handleSubmitResult(result);
    });
    if (pendingCreateGame) {
        pendingCreateGame = false;
        sendCreateGame();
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

function showGame(game) {
    $("#welcome-panel").hide();
    $("#game-id").text(game.gameId);
    $("#lobby-panel").show();
    updatePlayerList(game.players);
    $("#start-game").prop("disabled", false).toggle(isGameCreator);
    subscribeToGame(game.topic);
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
    latestGameState = state;
    $("#game-id").text(state.gameId);
    $("#lobby-panel").show();
    updatePlayerList(state.players);
    $("#game-action").text(state.lastAction || "");
    renderBoard(state.board || []);

    const started = !!state.started;
    $("#board-panel").toggle(started);
    $("#start-game").toggle(isGameCreator && !started);

    if (!started) {
        clearClaimState();
        $("#claim-status").text("");
        updateClaimControls();
        return;
    }

    // If server says claim is gone/expired or belongs to someone else, clear local selection.
    const myName = getPlayerName();
    const claimedByMe = state.claimedBy && state.claimedBy === myName;
    if (!claimedByMe && isClaimingSelection) {
        clearClaimState();
    }
    if (!state.claimedBy) {
        // No active claim on server; make sure stale local timers don't linger.
        if (isClaimingSelection || awaitingSetEvaluation) {
            clearClaimState();
        }
    }
    updateClaimControls();
}

function updatePlayerList(players) {
    const list = $("#player-list");
    list.empty();
    (players || []).forEach((player) => {
        list.append($("<li>").text(player));
    });
}

function renderBoard(cards) {
    const board = $("#board");
    board.empty();
    cards.forEach((card, index) => {
        const button = $("<button>")
            .attr("type", "button")
            .addClass("set-card")
            .attr("data-index", index)
            .toggleClass("selected", selectedCardIndexes.includes(index));

        button.append($("<div>").addClass("card-count").text("Card " + (index + 1)));
        button.append($("<div>").text("Color: " + card.color));
        button.append($("<div>").text("Shape: " + card.shape));
        button.append($("<div>").text("Shade: " + card.shade));
        button.append($("<div>").text("Number: " + (card.number + 1)));
        button.on("click", () => onCardSelected(index));
        board.append(button);
    });
    updateCardInteractivity();
}

function updateCardInteractivity() {
    const canSelect = isClaimingSelection && !awaitingSetEvaluation;
    $("#board .set-card").each(function () {
        const index = Number($(this).attr("data-index"));
        const isSelected = selectedCardIndexes.includes(index);
        const disableUnselected = !canSelect || (!isSelected && selectedCardIndexes.length >= 3);
        $(this).prop("disabled", disableUnselected && !isSelected);
    });
}

function updateClaimControls() {
    const started = !!(latestGameState && latestGameState.started);
    const someoneClaiming = !!(latestGameState && latestGameState.claimedBy);
    const myName = getPlayerName();
    const claimedByMe = !!(latestGameState && latestGameState.claimedBy && latestGameState.claimedBy === myName);

    if (!started) {
        $("#claim-set").prop("disabled", true).hide();
        $("#claim-status").text("");
        return;
    }

    $("#claim-set").show();
    const canClaim = !someoneClaiming && !isClaimingSelection && !awaitingSetEvaluation;
    $("#claim-set").prop("disabled", !canClaim);

    if (awaitingSetEvaluation) {
        $("#claim-status").text("Checking your set...");
        return;
    }
    if (isClaimingSelection) {
        updateClaimCountdown();
        return;
    }
    if (someoneClaiming) {
        $("#claim-status").text(claimedByMe ? "You are claiming..." : latestGameState.claimedBy + " is claiming...");
        return;
    }
    $("#claim-status").text("No active claim.");
}

function onCardSelected(index) {
    if (!isClaimingSelection || awaitingSetEvaluation) {
        return;
    }
    if (!Number.isInteger(index) || index < 0) {
        return;
    }
    const existing = selectedCardIndexes.indexOf(index);
    if (existing >= 0) {
        selectedCardIndexes.splice(existing, 1);
    } else {
        if (selectedCardIndexes.length >= 3) {
            return;
        }
        selectedCardIndexes.push(index);
    }
    renderBoard((latestGameState && latestGameState.board) || []);
    updateClaimControls();

    if (selectedCardIndexes.length === 3) {
        submitSelectedSet();
    }
}

function clearClaimTimers() {
    if (claimTimerId) {
        clearTimeout(claimTimerId);
        claimTimerId = null;
    }
    if (claimCountdownId) {
        clearInterval(claimCountdownId);
        claimCountdownId = null;
    }
}

function clearClaimState() {
    clearClaimTimers();
    isClaimingSelection = false;
    selectedCardIndexes = [];
    claimDeadline = 0;
    awaitingSetEvaluation = false;
    if (latestGameState) {
        renderBoard(latestGameState.board || []);
    }
    updateClaimControls();
}

function getPlayerName() {
    return $("#name").val().trim();
}

function updateClaimCountdown() {
    if (!isClaimingSelection || !claimDeadline) {
        return;
    }
    const remainingMs = Math.max(0, claimDeadline - Date.now());
    const seconds = (remainingMs / 1000).toFixed(1);
    $("#claim-status").text("Select 3 cards: " + seconds + "s left");
    if (remainingMs <= 0) {
        handleClaimTimeout();
    }
}

function startClaimWindow(expiresAt) {
    clearClaimTimers();
    isClaimingSelection = true;
    awaitingSetEvaluation = false;
    selectedCardIndexes = [];
    claimDeadline = Number(expiresAt) || (Date.now() + CLAIM_WINDOW_MS);
    renderBoard((latestGameState && latestGameState.board) || []);
    updateClaimControls();
    claimTimerId = setTimeout(handleClaimTimeout, Math.max(0, claimDeadline - Date.now()));
    claimCountdownId = setInterval(updateClaimCountdown, 100);
    updateClaimCountdown();
}

function handleClaimTimeout() {
    if (!isClaimingSelection || awaitingSetEvaluation) {
        return;
    }
    showGameStatus("Claim expired. You ran out of time.", false);
    clearClaimState();
    $("#claim-status").text("Claim expired.");
}

function claimSet() {
    if (!currentGameId || !stompClient.connected) {
        return;
    }
    if (!latestGameState || !latestGameState.started) {
        showGameStatus("Start the game before claiming a set.", false);
        return;
    }
    if (latestGameState.claimedBy || isClaimingSelection || awaitingSetEvaluation) {
        return;
    }
    stompClient.publish({
        destination: "/app/claim-set",
        body: JSON.stringify({ gameId: currentGameId })
    });
    $("#claim-set").prop("disabled", true);
}

function handleClaimResult(result) {
    if (!result) {
        return;
    }
    if (result.success) {
        showGameStatus(result.message || "Claim accepted.", true);
        startClaimWindow(result.expiresAt);
        return;
    }
    showGameStatus(result.message || "Could not claim set.", false);
    if (isClaimingSelection) {
        clearClaimState();
    } else {
        updateClaimControls();
    }
}

function submitSelectedSet() {
    if (!isClaimingSelection || awaitingSetEvaluation) {
        return;
    }
    if (!currentGameId || !stompClient.connected) {
        showGameStatus("Not connected.", false);
        clearClaimState();
        return;
    }
    if (selectedCardIndexes.length !== 3) {
        return;
    }
    awaitingSetEvaluation = true;
    clearClaimTimers();
    updateCardInteractivity();
    updateClaimControls();
    stompClient.publish({
        destination: "/app/submit-set",
        body: JSON.stringify({
            gameId: currentGameId,
            cardIndexes: selectedCardIndexes.slice()
        })
    });
}

function handleSubmitResult(result) {
    if (!result) {
        return;
    }
    awaitingSetEvaluation = false;
    const wasClaiming = isClaimingSelection;
    clearClaimTimers();
    isClaimingSelection = false;
    selectedCardIndexes = [];
    claimDeadline = 0;

    if (result.success) {
        showGameStatus(result.message || (result.setFound ? "Set found." : "Not a Set."), !!result.setFound);
    } else {
        showGameStatus(result.message || "Could not submit set.", false);
    }

    // The server publishes a fresh game state after submit; render current board and reset local UI.
    if (latestGameState) {
        renderBoard(latestGameState.board || []);
    } else if (wasClaiming) {
        $("#board .set-card").removeClass("selected");
    }
    updateClaimControls();
}

function resetGame() {
    currentGameTopic = null;
    if (gameSubscription) {
        gameSubscription = null;
    }
    isGameCreator = false;
    currentGameId = null;
    latestGameState = null;
    clearClaimTimers();
    isClaimingSelection = false;
    selectedCardIndexes = [];
    claimDeadline = 0;
    awaitingSetEvaluation = false;
    $("#game-status").hide().text("");
    $("#welcome-panel").show();
    $("#lobby-panel").hide();
    $("#game-id").text("");
    $("#player-list").empty();
    $("#game-action").text("");
    $("#board").empty();
    $("#board-panel").hide();
    $("#claim-status").text("");
    $("#claim-set").prop("disabled", false).show();
    $("#start-game").prop("disabled", false).hide();
}

function connect() {
    stompClient.activate();
}

function sendCreateGame() {
    stompClient.publish({
        destination: "/app/create-game",
        body: JSON.stringify({'name': $("#name").val()})
    });
}

function createGame() {
    if (stompClient.connected) {
        sendCreateGame();
        return;
    }
    pendingCreateGame = true;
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
    $("#start-game").prop("disabled", true);
}

function joinGame() {
    clearJoinError();
    const request = {
        gameId: $("#game-code").val().trim(),
        name: $("#name").val().trim()
    };
    if (!request.gameId) {
        showJoinError("Enter a game ID.");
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
    $("#join-game").click(() => {
        clearJoinError();
        $("#join-game-modal").modal("show");
    });
    $("#join-game-submit").click(() => joinGame());
    $("#create-game").click(() => createGame());
    $("#start-game").click(() => startGame());
    $("#claim-set").click(() => claimSet());
});
