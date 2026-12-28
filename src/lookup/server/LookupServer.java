package lookup.server;


import lookup.questions.QuestionManager;

import java.io.*;
import java.net.*;
import java.util.*;

public class LookupServer {

    private static ServerSocket serverSocket;
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {

        serverSocket = new ServerSocket(PORT);
        System.out.println("Lookup Server Started...");
        QuestionManager questionManager = new QuestionManager();
        questionManager.loadQuestions();

        while (true) {
            try {
                Socket link = serverSocket.accept();
                System.out.println("A client is connected : " + link);

                new LookupClientHandler(link, questionManager).start();
                System.out.println("Assigned new thread for this client");

            } catch (Exception e) {
                System.out.println("Connection error: " + e.getMessage());
            }
        }
    }

}