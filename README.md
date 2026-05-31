# Blokus – Group 7

A full-stack implementation of the **Blokus** board game built with Java. Supports Classic, Duo, and Junior game modes with singleplayer and multiplayer sessions.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | JavaFX 21 |
| Backend | Jetty 9 + Jersey 2 (REST) |
| Real-time | WebSocket (Jetty) |
| Database | SQLite (via `sqlite-jdbc`) |
| Build | Maven 3, Java 17 |

---

## Features

- **Three game modes** – Classic (4 players, 20×20), Duo (2 players, 14×14), Junior (2 players, simplified pieces)
- **Multiplayer lobby system** – create or join sessions, lobby chat, ready/start flow
- **User accounts** – register, login, profile management, avatar selection
- **Themes** – three selectable UI themes per player
- **In-game** – real-time board updates via WebSocket, in-game chat, leaderboard
- **Round system** – multi-round sessions with per-round variant selection
- **Settings** – sound control, resolution, dark/light mode

---

## Project Structure

```
bloks7/
├── back-end/          # Jetty/Jersey REST API + WebSocket server
│   └── src/main/java/de/blokus/
│       ├── game/      # Board, pieces, game logic
│       ├── modes/     # Classic, Duo, Junior rule implementations
│       └── shared/    # Shared request/response DTOs
├── front-end/         # JavaFX GUI
│   └── src/main/java/de/blokus/gui/
│       ├── controller/ # Screen controllers
│       └── ...        # Overlays, scene management, themes
└── pom.xml            # Parent Maven POM
```

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- A [Turso](https://turso.tech) database (free tier works)

### Configuration

The backend requires a `config.properties` file with your Turso database credentials. This file is **not committed** — copy the example template and fill in your own values:

```bash
cp back-end/src/main/resources/config.properties.example \
   back-end/src/main/resources/config.properties
```

Then edit `config.properties`:

```properties
turso.url=your-database.region.turso.io
turso.token=your-turso-jwt-token
```

You can find your URL and token in the [Turso dashboard](https://app.turso.tech) under your database → **Connect**.

### Build

```bash
mvn clean package
```

### Run the Backend

```bash
cd back-end
mvn exec:java
```

The REST API starts on `http://localhost:8080` by default.

### Run the Frontend

```bash
cd front-end
mvn javafx:run
```

---

## Game Rules

Blokus is a strategy board game where each player places polyomino pieces on the board. Every new piece must touch at least one of the player's own pieces **corner-to-corner** — never edge-to-edge. The player who places the most squares wins.

---

## License

This project was developed as part of the **Software Engineering Practical Course (SWT Praktikum)**.
