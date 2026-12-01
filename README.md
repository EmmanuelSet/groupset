# Group Set
Started from the tutorial: 
[Using WebSocket to build an interactive web application](https://spring.io/guides/gs/messaging-stomp-websocket/)

# Getting Started

Your environment should be using Java 25. 

If using IntelliJ IDEA, open the Project Structure dialog (in the File menu), and set the SDK to temurin-25, and set Language level to "SDK default". 


## Dev Container
This project includes a Dev Container configuration built on Microsoft's Java Development image. It is pre-set with Java 25 and gradle. Once it does its first-time build, you may start a new terminal and run the gradle commands normally, such as:

```bash
vscode ➜ /workspaces/groupset (main) $  ./gradlew bootRun
```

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