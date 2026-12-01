const stompClient = new StompJs.Client({
    brokerURL: 'ws://localhost:8080/game-websocket'
});

let pendingCreateGame = false;

stompClient.onConnect = (frame) => {
    setConnected(true);
    console.log('Connected: ' + frame);
    stompClient.subscribe('/user/queue/game-created', (response) => {
        const gameId = JSON.parse(response.body).gameId;
        $("#game-id").text(gameId);
        $("#lobby-panel").show();
    });
    if (pendingCreateGame) {
        pendingCreateGame = false;
        sendCreateGame();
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
    console.log('Disconnected');
};

function setConnected(connected) {
    const status = $("#websocket-status");
    status.text(connected ? "Connected" : "Disconnected");
    status.toggleClass("label-success", connected);
    status.toggleClass("label-default", !connected);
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

$(function () {
    $("form").on('submit', (e) => e.preventDefault());
    setConnected(false);
    $( "#join-game" ).click(() => {
        $("#join-game-modal").modal("show");
    });
    $( "#create-game" ).click(() => createGame());
});