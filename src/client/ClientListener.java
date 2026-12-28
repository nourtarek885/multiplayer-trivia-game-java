package client;

import java.net.Socket;
import java.util.Scanner;

public class ClientListener extends Thread {

    private Scanner input;
    private Socket socket;

    public ClientListener(Scanner input, Socket socket){
        this.input = input;
        this.socket = socket;
    }

    @Override
    public void run() {

        try {
            while (true) {

                if(!input.hasNextLine()) break;

                String msg = input.nextLine();
                System.out.println(msg);
            }
        } catch (Exception ignored) {}
    }
}