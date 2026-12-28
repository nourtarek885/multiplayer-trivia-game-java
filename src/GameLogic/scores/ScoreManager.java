package GameLogic.scores;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class ScoreManager {
    public List<Integer> loadScore(String username){
        List<Integer> score = new ArrayList<>();
        try (Stream<String> lines = Files.lines(Paths.get("src/data/scores.txt"))) {
            for (String line : (Iterable<String>) lines::iterator) {
                String[] parts = line.split(",");
                if(parts.length < 2){
                    continue;
                }
                String fileUsername = parts[0].trim();
                if(fileUsername.equals(username)){
                    for(int i = 1; i < parts.length; i++){
                        score.add(Integer.parseInt(parts[i].trim()));
                    }
                    break;
                }
            }
        } catch (IOException e){
            e.printStackTrace();
        }
        return score;
    }

    public void saveToFile(String username, String score){
        try {

            if(!Files.exists(Paths.get("src/data/scores.txt"))){
                Files.createFile(Paths.get("src/data/scores.txt"));
            }
            List<String> writer = Files.readAllLines(Paths.get("src/data/scores.txt"));
            boolean seen = false;

            for (int i = 0; i < writer.size(); i++){
                String[] parts = writer.get(i).split(",");
                String user = parts[0].trim();

                if(user.equals(username)){
                    writer.set(i,writer.get(i) + "," + score);
                    seen = true;
                    break;
                }
            }
            if(!seen){
                writer.add(username + "," + score);
            }

            Files.write(Paths.get("src/data/scores.txt"), writer);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getTop(){
        String top = "";
        int max = 0;

        try (Stream<String> lines = Files.lines(Paths.get("src/data/scores.txt"))) {
            for (String line : (Iterable<String>) lines::iterator) {
                String[] parts = line.split(",");
                if(parts.length < 2){
                    continue;
                }
                String user = parts[0].trim();
                for(int i = 1; i < parts.length; i++){
                    int score = Integer.parseInt(parts[i].trim());

                    if(score > max){
                        max = score;
                        top = user;
                    }
                }
            }
        } catch (IOException e){
            e.printStackTrace();
        }
        return top;
    }

    public int getMax(){
        String top = "";
        int max = 0;

        try (Stream<String> lines = Files.lines(Paths.get("src/data/scores.txt"))) {
            for (String line : (Iterable<String>) lines::iterator) {
                String[] parts = line.split(",");
                if(parts.length < 2){
                    continue;
                }
                String user = parts[0].trim();
                for(int i = 1; i < parts.length; i++){
                    int score = Integer.parseInt(parts[i].trim());

                    if(score > max){
                        max = score;
                        top = user;
                    }
                }
            }
        } catch (IOException e){
            e.printStackTrace();
        }
        return max;
    }
}