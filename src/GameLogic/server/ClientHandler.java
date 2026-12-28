package GameLogic.server;

import GameLogic.game.GameRoom;
import GameLogic.scores.ScoreManager;
import GameLogic.users.UserManager;

import java.io.*;
import java.net.*;
import java.util.*;

public class ClientHandler extends Thread {
    private Socket link;
    private Scanner input;
    private PrintWriter output;
    private String username;
    private volatile GameRoom currentRoom;

    public Scanner getInput() {
        return input;
    }

    public PrintWriter getOutput() {
        return output;
    }

    public ClientHandler(Socket socket) throws IOException {
        this.link = socket;
        this.input = new Scanner(socket.getInputStream());
        this.output = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {
            if (!authenticate()) {
                closeConnection();
                return;
            }

            if ("admin".equals(username)) {
                handleAdmin();
            } else {
                handlePlayer();
            }

        } finally {
            cleanup();
        }
    }

    private boolean authenticate() {
        UserManager user = new UserManager();

        while (true) {
            output.println("1- Login\n2- Register\nPress '-' to exit");

            if (!input.hasNextLine()) return false;

            String choice = input.nextLine().trim();

            if (choice.equals("-")) return false;

            int ch;
            try {
                ch = Integer.parseInt(choice);
            } catch (Exception e) {
                output.println("Invalid input.");
                continue;
            }

            if (ch == 1) {
                if (handleLogin(user)) return true;
            } else if (ch == 2) {
                if (handleRegister(user)) return true;
            } else {
                output.println("Invalid choice.");
            }
        }
    }

    private boolean handleLogin(UserManager user) {
        output.println("Enter username:");
        if (!input.hasNextLine()) return false;
        username = input.nextLine().trim();

        output.println("Enter password:");
        if (!input.hasNextLine()) return false;
        String password = input.nextLine();

        String result = user.login(username, password);

        switch (result) {
            case "404":
                output.println("404 Unauthorized: User not found");
                return false;
            case "401":
                output.println("401 Unauthorized: Wrong password");
                return false;
            case "200":
                output.println("Login Successful");
                GameServer.addClientHandler(username, this);
                return true;
            default:
                output.println("Error.");
                return false;
        }
    }

    private boolean handleRegister(UserManager user) {
        output.println("Enter your name:");
        if (!input.hasNextLine()) return false;
        String name = input.nextLine();

        output.println("Enter username:");
        if (!input.hasNextLine()) return false;
        username = input.nextLine().trim();

        output.println("Enter password:");
        if (!input.hasNextLine()) return false;
        String password = input.nextLine();

        String result = user.register(name, username, password);

        if (result.equals("taken")) {
            output.println("Username is already reserved");
            return false;
        }

        output.println("Register Successful");
        GameServer.addClientHandler(username, this);
        return true;
    }

    private void handleAdmin() {
        while (true) {
            output.println("=== ADMIN PANEL ===");
            output.println("1- View connected players\n2- Player with most wins\n3- Total questions played\n4- Highest score ever\n5- Exit");

            if (!input.hasNextLine()) return;

            String line = input.nextLine().trim();

            if (line.equals("-")) return;

            int menu;
            try {
                menu = Integer.parseInt(line);
            } catch (Exception e) {
                output.println("Invalid input.");
                continue;
            }

            if (menu == 5) {
                sendMessage("Goodbye!");
                return;
            }

            switch (menu) {
                case 1:
                    output.println("Total Connected Player: " + GameServer.getConnectPlayers());
                    break;
                case 2:
                    output.println("Player With Most Wins: " + new ScoreManager().getTop());
                    break;
                case 3:
                    output.println("Total Questions Played: " + GameServer.totalQuestionsPlayed);
                    break;
                case 4:
                    output.println("Highest Score Ever: " + new ScoreManager().getMax());
                    break;
                default:
                    output.println("Invalid choice.");
            }
        }
    }

    private void handlePlayer() {
        while (true) {
            output.println("1- Single Player\n2- MultiPlayer\n3- Random Trivia\n4- Score History\n5- Quit");

            if (!input.hasNextLine()) return;

            String line = input.nextLine().trim();

            if (line.equals("-")) return;

            int menu;
            try {
                menu = Integer.parseInt(line);
            } catch (Exception e) {
                output.println("Invalid input.");
                continue;
            }

            if (menu == 5) {
                sendMessage("Goodbye!");
                closeConnection();
                return;
            }

            switch (menu) {
                case 1:
                    startSinglePlayer();
                    waitForGameEnd();
                    break;
                case 2:
                    output.println("1- Public Room\n2- Teams");

                    if (!input.hasNextLine()) return;
                    int sub = Integer.parseInt(input.nextLine().trim());

                    if (sub == 1) {
                        output.println("Joining public room...");
                        GameServer.gameManager.joinPublicRoom(this);
                    }
                    else if (sub == 2) {
                        handleTeams();
                    }

                    new Thread(this::handleGameInput).start();
                    waitForGameEnd();

                    break;
                case 3:
                    startRandomGame();
                    waitForGameEnd();
                    break;
                case 4:
                    showScoreHistory();
                    break;
                default:
                    output.println("Invalid choice.");
            }
        }
    }

    private void waitForGameEnd() {
        while (currentRoom != null) {
            try { Thread.sleep(100); } catch (Exception ignored) {}
        }
        clearInputBuffer();
    }

    private void clearInputBuffer() {
        try {
            while (input.hasNextLine()) {
                input.nextLine();
            }
        } catch (Exception ignored) {}
    }

    private void startSinglePlayer() {
        GameRoom room = new GameRoom();
        room.addPlayer(this);
        setRoom(room);

        output.println("Choose: category / difficulty / random");

        if (!input.hasNextLine()) return;
        String selection = input.nextLine().trim();

        if (selection.equals("-")) {
            currentRoom = null;
            return;
        }

        if (selection.equalsIgnoreCase("category")) {
            output.println("Enter category:");
            if (!input.hasNextLine()) return;
            room.setRoomCategory(input.nextLine().trim());
        } else if (selection.equalsIgnoreCase("difficulty")) {
            output.println("Enter difficulty:");
            if (!input.hasNextLine()) return;
            room.setRoomDifficulty(input.nextLine().trim());
        }

        new Thread(room::startGame).start();
        new Thread(this::handleGameInput).start();
    }

    private void startRandomGame() {
        GameRoom room = new GameRoom();
        room.addPlayer(this);
        setRoom(room);

        new Thread(room::startGame).start();
        new Thread(this::handleGameInput).start();
    }

    private void showScoreHistory() {
        ScoreManager scoreManager = new ScoreManager();
        List<Integer> scores = scoreManager.loadScore(username);

        if (scores.isEmpty()) {
            output.println("You have no previous scores yet.");
        } else {
            output.println("Your previous scores:");
            for (int i = 0; i < scores.size(); i++) {
                output.println("Game " + (i + 1) + ": " + scores.get(i));
            }
        }
    }

    private void handleGameInput() {
        try {
            while (currentRoom != null) {

                if (!input.hasNextLine()) break;

                String ans = input.nextLine().trim().toUpperCase();

                if (currentRoom == null) break;

                if (ans.equals("-")) {
                    sendMessage("You left the room.");

                    GameRoom room = currentRoom;
                    currentRoom = null;

                    if (room != null) {
                        synchronized (room) {
                            room.getPlayers().remove(this);
                        }
                    }
                    break;
                }

                if (!ans.matches("[ABCD]")) continue;

                GameRoom room = currentRoom;
                if (room != null) {
                    room.submitAnswer(this, ans);
                }
            }
        } catch (Exception ignored) {}
    }

    private void cleanup() {
        try {
            if (username != null) {
                GameServer.removeClientHandler(username);
            }

            GameRoom room = currentRoom;
            currentRoom = null;

            if (room != null) {
                synchronized (room) {
                    room.getPlayers().remove(this);
                }
            }

            closeConnection();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void closeConnection() {
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (link != null && !link.isClosed()) link.close();
        } catch (IOException e) {}
    }

    public synchronized void sendMessage(String message) {
        output.println(message);
    }

    public void setRoom(GameRoom room) {
        this.currentRoom = room;
    }

    public GameRoom getCurrentRoom() {
        return currentRoom;
    }

    public String getUsername() {
        return username;
    }

    private void handleTeams(){
        output.println("Enter Team Name:");
        if (!input.hasNextLine()) return;
        String name = input.nextLine().trim();
        currentRoom = new GameRoom();
        GameServer.gameManager.addTeam(name, this);
        

    }
}
