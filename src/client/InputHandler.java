package client;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class InputHandler extends Thread {

    private Scanner input;
    private PrintWriter output;
    private Socket socket;

    public InputHandler(Scanner input, PrintWriter output, Socket socket){
        this.input = input;
        this.output = output;
        this.socket = socket;
    }

    @Override
    public void run() {

        try {
            while (true) {

                if(!input.hasNextLine()) break;

                String msg = input.nextLine();
                output.println(msg);

                if(msg.equals("-") || msg.equals("5")){
                    socket.close();
                    break;
                }
            }
        } catch (Exception ignored) {}
    }
}