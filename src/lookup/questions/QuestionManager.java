package lookup.questions;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class QuestionManager {

    private List<Question> questions;

    public QuestionManager(){
        this.questions = new ArrayList<>();
    }

    public void loadQuestions() {
        try (Stream<String> lines = Files.lines(Paths.get("src/lookup/data/questions.txt"))) {
            for (String line : (Iterable<String>) lines::iterator) {
                String[] parts = line.split("\\|");
                if(parts.length < 8) continue;

                questions.add(new Question(
                        parts[0].trim(),
                        parts[1].trim(),
                        parts[2].trim(),
                        parts[3],
                        parts[4],
                        parts[5],
                        parts[6],
                        parts[7]
                ));
            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public Question randomQuestion(){
        if(questions.isEmpty()) return null;
        return questions.get(new Random().nextInt(questions.size()));
    }

    public Question getQuestionByCategory(String cat){
        List<Question> list = new ArrayList<>();

        for(Question q : questions){
            if(q.getCategory().trim().equalsIgnoreCase(cat.trim())){
                list.add(q);
            }
        }

        if(list.isEmpty()) return null;

        return list.get(new Random().nextInt(list.size()));
    }

    public Question getQuestionByDifficulty(String diff){
        List<Question> list = new ArrayList<>();

        for(Question q : questions){
            if(q.getDifficulty().trim().equalsIgnoreCase(diff.trim())){
                list.add(q);
            }
        }

        if(list.isEmpty()) return null;

        return list.get(new Random().nextInt(list.size()));
    }
}