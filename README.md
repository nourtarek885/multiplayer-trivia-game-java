# Multiplayer Trivia Game 🎮

A multiplayer, client-server Trivia Game developed using Java Socket Programming and Multithreading. The application allows users to play trivia individually or compete with other players through public game rooms and team-based matches.

The project follows a distributed architecture consisting of a Game Server, a separate Lookup Server, and multiple clients communicating over TCP sockets.

## ✨ Features

### User Authentication
- User registration and login.
- Username and password validation.
- Handling invalid login and registration attempts.

### Game Modes
- **Single Player:** Play trivia individually.
- **Public Multiplayer:** Join a public game room and play with other connected users.
- **Team Mode:** Create or join teams and compete against another team.
- **Random Trivia:** Play with randomly selected questions from different categories and difficulty levels.

### Trivia Gameplay
- Multiple-choice questions organized by category and difficulty.
- Timed questions with countdown updates.
- Answer validation and score calculation.
- Automatic progression between questions.
- Final results displaying players' scores and answer details.

### Additional Features
- **Separate Lookup Server:** Handles question retrieval based on selected categories and difficulty levels.
- **Multithreading:** Supports multiple clients connecting and playing concurrently.
- **Score History:** Stores players' previous game scores.
- **Admin Panel:** Provides game statistics, including connected players, total questions played, highest score, and player with the most wins.
- **File-Based Storage:** Stores user information, game configuration, questions, and score history.

## 🛠️ Technologies Used

- Java (JDK 17+)
- Java Socket Programming
- TCP/IP Networking
- Multithreading
- Client-Server Architecture
- File Handling
- Object-Oriented Programming (OOP)

## 🏗️ System Architecture

The application consists of three main components:

```mermaid
flowchart TD
    C1[Client 1]
    C2[Client 2]
    C3[Client 3]
    C4[Client 4]

    GS[Game Server]
    LS[Lookup Server]
    QB[(Questions Bank)]
    DB[(Users, Scores & Config)]

    C1 <-->|TCP Socket| GS
    C2 <-->|TCP Socket| GS
    C3 <-->|TCP Socket| GS
    C4 <-->|TCP Socket| GS

    GS <-->|Question Requests| LS
    LS --> QB
    GS <--> DB
```

- **Game Server:** Manages client connections, authentication, game sessions, multiplayer rooms, teams, and scoring.
- **Lookup Server:** Handles question retrieval and supports multiple simultaneous requests.
- **Clients:** Allow users to register, log in, select game modes, and participate in trivia games.

## 📂 Project Structure

```text
multiplayer-trivia-game-java/
│
├── src/
│   ├── client/
│   │   ├── GameClient.java
│   │   ├── ClientListener.java
│   │   └── InputHandler.java
│   │
│   ├── GameLogic/
│   │   ├── game/
│   │   ├── network/
│   │   ├── scores/
│   │   ├── server/
│   │   └── users/
│   │
│   ├── lookup/
│   │   ├── data/
│   │   ├── questions/
│   │   └── server/
│   │
│   └── data/
│       ├── config.txt
│       ├── scores.txt
│       └── users.txt
│
├── document.txt
├── README.md
└── .gitignore
```

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK) 17 or later.
- IntelliJ IDEA or another Java IDE.

### Running the Application

The application requires two servers to be running before starting the clients.

**Step 1: Start the Lookup Server**

Run:

```java
lookup.server.LookupServer
```

This starts the Lookup Server, which listens for question retrieval requests.

**Step 2: Start the Game Server**

Run:

```java
GameLogic.server.GameServer
```

This starts the Game Server and allows clients to connect.

**Step 3: Start the Game Client**

Run:

```java
client.GameClient
```

The client will connect to the Game Server and display the available options.

### Running Multiple Clients

To allow multiple players to participate simultaneously:

1. Open the `GameClient.java` run configuration in your IDE.
2. Enable **Allow multiple instances** (or the equivalent parallel-run option in your IDE).
3. Run `GameClient.java` multiple times.

Each instance represents a separate player connecting to the server.

**Important:** Start the servers only once, then launch as many client instances as needed.

Make sure the working directory is set to the project root so the application can access its data files correctly.

## ⚙️ Game Configuration

The game settings are stored in `src/data/config.txt`.

| Setting | Value | Description |
|---|---:|---|
| minPlayers | 2 | Minimum players required |
| maxPlayers | 4 | Maximum players allowed |
| questionTimer | 15 seconds | Time allowed to answer each question |

## 📋 Design Assumptions

The following scoring rules and decisions were adopted during development:

1. **Scoring System:** Each correctly answered question awards 1 point.
2. **Team Scoring:** In team mode, when a team member answers a question correctly, both teams receive one point.

These assumptions define the scoring behavior implemented in the project.

## 👥 Team & Contribution

Developed as a university Distributed Systems assignment by a team of three.

I took primary responsibility for the implementation and development of the project.

## 🎓 Learning Outcomes

Through this project, I gained practical experience with:

- Building distributed applications using Java Socket Programming.
- Understanding client-server communication.
- Implementing multithreaded server applications.
- Managing concurrent client connections.
- Designing separate services for different responsibilities.
- Handling network communication and client requests.
- Implementing real-time multiplayer game logic.
- Managing persistent data using file handling.

---

**Project:** Distributed Systems – Assignment 1  
**Semester:** Winter 2026  
**Language:** Java  
**JDK:** 17+
