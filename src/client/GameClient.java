package client;

import java.io.*;
import java.net.*;
import java.util.*;

public class GameClient {

    private static final int PORT = 1234;
    private static final String host = "127.0.0.1";

    public static void main(String[] args) {

        try {
            Socket socket = new Socket(host, PORT);

            Scanner networkInput = new Scanner(socket.getInputStream());
            PrintWriter networkOutput = new PrintWriter(socket.getOutputStream(), true);
            Scanner userInput = new Scanner(System.in);

            Thread listener = new Thread(() -> {
                try {
                    while (networkInput.hasNextLine()) {
                        System.out.println(networkInput.nextLine());
                    }
                } catch (Exception ignored) {}
            });

            Thread sender = new Thread(() -> {
                try {
                    while (true) {
                        if(!userInput.hasNextLine()) break;

                        String input = userInput.nextLine();
                        networkOutput.println(input);

                        if(input.equals("-") || input.equals("5")){
                            socket.close();
                            break;
                        }
                    }
                } catch (Exception ignored) {}
            });

            listener.start();
            sender.start();

            listener.join();
            sender.join();

        } catch (Exception e) {}
    }
}