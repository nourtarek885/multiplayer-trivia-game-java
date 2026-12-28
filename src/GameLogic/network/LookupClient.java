package GameLogic.network;

import lookup.questions.Question;

import java.io.*;
import java.net.*;
import java.util.*;

public class LookupClient {
    private static final int PORT = 8080;
    private static final String host = "127.0.0.1";


    public Question requestQuestion(String request){
        try {
            Socket socket = new Socket(host, PORT);

            Scanner networkInput = new Scanner(socket.getInputStream());
            PrintWriter networkOutput = new PrintWriter(socket.getOutputStream(), true);

            networkOutput.println(request);
            String response = networkInput.nextLine();

            String[] question = response.split("\\|");

            if(question.length < 9){
                networkInput.close();
                networkOutput.close();
                socket.close();
                return null;
            }

            if(question[0].equals("ERROR")){
                networkInput.close();
                networkOutput.close();
                socket.close();
                return null;
            }

            if (!question[0].equals("QUESTION")){
                networkInput.close();
                networkOutput.close();
                socket.close();
                return null;
            }

            Question q = new Question(
                    question[1],
                    question[2],
                    question[3],
                    question[4],
                    question[5],
                    question[6],
                    question[7],
                    question[8]);

            networkInput.close();
            networkOutput.close();
            socket.close();
            return q;

        }catch (IOException e){
            e.printStackTrace();
        }
        return null;
    }

    public Question requestRandom(){
        return requestQuestion("GET_RANDOM");
    }

    public Question requestByCategory(String cat) {
        return requestQuestion("GET_CATEGORY|" + cat);
    }

    public Question requestByDifficulty(String diff) {
        return requestQuestion("GET_DIFFICULTY|" + diff);
    }
}