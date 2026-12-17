# QuizArena

Real-time multiplayer quiz in Java: TCP sockets, Swing GUI and SQLite.
Players join a lobby, answer the same 5 questions at the same time (15 s each), and see a live scoreboard.
Final scores are saved in a database (all-time top 5).

EF234302 Object-Oriented Programming – Final Project. Full documentation: `Report.pdf`.

## Requirements

Java 17+ and Maven 3.8+.

## Build and run

```bash
mvn package                                   # compiles, runs the tests, creates target/quizarena.jar
java -jar target/quizarena.jar server         # server on port 5555 (or run-server.sh / .bat)
java -jar target/quizarena.jar client         # one per player (or run-client.sh / .bat)
```

Options: `server <port> <dbFile>` (default `5555 quizarena.db`). The database file is created automatically.

## How to play

1. Enter a name, the server address (`localhost`) and the port, then click **Play**.
2. With at least 2 players in the lobby, anyone clicks **Start game**.
3. Answer each question before the timer ends. The correct answer and the scores are shown after each question.

## Project structure

```
src/main/java/com/quizarena
├── common/      Protocol, Message, Question        shared by client and server
├── server/      QuizServer, ClientHandler, GameManager, ...
│   └── db/      Database, repositories (SQLite)
└── client/      ServerConnection, ClientController
    └── ui/      Swing screens
```

## Protocol (one text line per message, fields separated by `|`)

| Client → Server | Server → Client |
|---|---|
| `LOGIN\|name`, `START`, `ANSWER\|n\|choice`, `PING`, `QUIT` | `WELCOME`, `PLAYERS`, `GAME_START`, `QUESTION`, `REVEAL`, `SCORES`, `END`, `LEFT`, `PONG`, `ERROR`, `SHUTDOWN` |

## Tests

```bash
mvn test
```

9 JUnit tests: protocol, database, game logic with stubs, and integration tests with real sockets
(full game, client down, server down, 20 concurrent clients).

## Troubleshooting

| Problem | Solution |
|---|---|
| "Cannot reach the server" | Start the server first; check address, port and firewall. |
| `Address already in use` | Another server runs on that port: stop it or use `server 6000`. |
| Start button disabled | At least 2 players are needed. |
| `UnsupportedClassVersionError` | Install Java 17 or newer. |
