package lookup.server;

import lookup.questions.Question;
import lookup.questions.QuestionManager;

import java.io.*;
import java.net.*;
import java.util.*;

public class LookupClientHandler extends Thread{

    private Socket link;
    private QuestionManager questionManager;
    private Scanner input;
    private PrintWriter output;

    public LookupClientHandler(Socket socket, QuestionManager questionManager) throws IOException {
        this.link = socket;
        this.questionManager = questionManager;
        this.input = new Scanner(socket.getInputStream());
        this.output = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run() {
        String request = input.nextLine();
        String[] parts = request.split("\\|");

        if(parts[0].equals("GET_RANDOM")){
            Question q = questionManager.randomQuestion();
            if(q == null){
                output.println("ERROR|NO_QUESTIONS");
            }
            else{
                output.println("QUESTION|" +
                        q.getQuestion() + "|"
                        + q.getCategory() + "|"
                        + q.getDifficulty() + "|"
                        + q.getChoiceA() + "|"
                        + q.getChoiceB() + "|"
                        + q.getChoiceC() + "|"
                        + q.getChoiceD() + "|"
                        + q.getAns()
                );
            }
        }
        else if(parts[0].equals("GET_CATEGORY")){
            if(parts.length < 2){
                output.println("ERROR|INVALID_REQUEST");
                closeConnection();
                return;
            }

            Question q = questionManager.getQuestionByCategory(parts[1]);

            if(q == null){
                output.println("ERROR|NO_QUESTIONS");
            }
            else{
                output.println("QUESTION|" +
                        q.getQuestion() + "|"
                        + q.getCategory() + "|"
                        + q.getDifficulty() + "|"
                        + q.getChoiceA() + "|"
                        + q.getChoiceB() + "|"
                        + q.getChoiceC() + "|"
                        + q.getChoiceD() + "|"
                        + q.getAns()
                );
            }
        }
        else if(parts[0].equals("GET_DIFFICULTY")){
            if(parts.length < 2){
                output.println("ERROR|INVALID_REQUEST");
                closeConnection();
                return;
            }

            Question q = questionManager.getQuestionByDifficulty(parts[1]);

            if(q == null){
                output.println("ERROR|NO_QUESTIONS");
            }
            else{
                output.println("QUESTION|" +
                        q.getQuestion() + "|"
                        + q.getCategory() + "|"
                        + q.getDifficulty() + "|"
                        + q.getChoiceA() + "|"
                        + q.getChoiceB() + "|"
                        + q.getChoiceC() + "|"
                        + q.getChoiceD() + "|"
                        + q.getAns()
                );
            }
        }
        else{
            output.println("ERROR|INVALID_REQUEST");
        }
        if(!input.hasNextLine()){
            closeConnection();
        }
    }

    private void closeConnection(){
        try{
            link.close();
        } catch (IOException e){
            e.printStackTrace();
        }
    }

}