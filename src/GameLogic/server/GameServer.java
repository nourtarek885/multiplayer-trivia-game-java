package GameLogic.server;

import GameLogic.game.GameManager;
import GameLogic.scores.ScoreManager;
import GameLogic.users.UserManager;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GameServer {

    private static ServerSocket serverSocket;
    private static final int PORT = 1234;
    private static Map<String, ClientHandler> players = new ConcurrentHashMap<>();
    public static GameManager gameManager = new GameManager();
    public static GameConfig gameConfig = new GameConfig();
    public static int totalQuestionsPlayed;

    public static void main(String[] args) throws IOException {

        gameConfig.loadConfig();
        serverSocket = new ServerSocket(PORT);
        System.out.println("Game Server Started...");
        UserManager userManager = new UserManager();
        ScoreManager scoreManager = new ScoreManager();
        userManager.loadUsers();


        while (true) {
            try {

                Socket link = serverSocket.accept();
                System.out.println("A new player is connected : " + link);

                new ClientHandler(link).start();
                System.out.println("Assigned new thread for this player");


            } catch (Exception e) {
                System.out.println("Connection error: " + e.getMessage());
            }
        }
    }

    public synchronized static void addClientHandler(String username, ClientHandler client) {
        players.put(username, client);
    }

    public synchronized static void removeClientHandler(String username) {
        players.remove(username);
    }

    public static int getConnectPlayers(){
        return players.size();
    }

    public static GameManager getGameManager(){
        return gameManager;
    }
}