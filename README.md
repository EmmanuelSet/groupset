# Group Set

# Getting Started

Your environment should be using Java 25.

If using IntelliJ IDEA, open the Project Structure dialog (in the File menu), and set the SDK to temurin-25, and set
Language level to "SDK default".

Run the server with the gradle task `bootRun`

```
./gradlew bootRun
```

You can then open up your browser and go to http://localhost:8080

PRO TIP: double-tap the left shift key to search for a file by name, so you don't have to navigate through Java's huge
directory structure! (works in IntelliJ IDEA)

## Dev Container

This project includes a Dev Container configuration built on Microsoft's Java Development image. It is pre-set with Java
25 and gradle. Once it does its first-time build, you may start a new terminal and run the gradle commands normally.

## Gradle Tasks

The important Gradle tasks are `bootRun` and `check`.

`bootRun` runs the full application. This is provided by the Spring framework.

`check` runs all code tests (unit tests) and code checks (code style).

## Navigating the Source Code

The server application code is located in:

```
src/main/java/edu/emmanuel/groupset/
```

The client web code is located in:

```
src/main/resources/static/
```

# Building the Simulation

The core of the game is the simulation, which lives in the `GameState` class. That is invoked in the `GameSession` class
represents an active game, and uses a `GameState` to simulate the actual game itself: the cards, what's on the table,
etc.

## Simulation Driver

There is an interactive plain-java driver program that can be run in the terminal to test the simulation. Run it with:

```bash
./gradlew runSimulation
```

It can:

- instantiate a `GameState` object
- trigger "start game" in that GameState
- display the game state: how many cards are in the deck, what cards are on the table
- trigger the set-claim method of the GameState, which changes the state of the game to waiting for a set to check for
  validity
- allows the user to select cards through the keyboard interface (typing is ok), and invoking the `checkSet` method
- if the `checkSet` method returns true, calls `replaceCards` to replace those cards.

Most of these features are not yet implemented in the simulation, so the driver will be updated as they are. The driver
currently shows the deck size and accepts three manually entered cards for `checkSet`; table handling and card
replacement remain stubs.

## Misc

Started from the tutorial:
[Using WebSocket to build an interactive web application](https://spring.io/guides/gs/messaging-stomp-websocket/)