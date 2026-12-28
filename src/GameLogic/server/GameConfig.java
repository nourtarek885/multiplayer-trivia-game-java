package GameLogic.server;

import java.io.*;
import java.nio.file.*;
import java.util.stream.*;

public class GameConfig {

    private int minPlayers;
    private int maxPlayers;
    private int timer;

    public void loadConfig() {
        try (Stream<String> lines = Files.lines(Paths.get("src/data/config.txt"))) {
            for (String line : (Iterable<String>) lines::iterator) {
                String[] parts = line.split("=");
                if(parts.length < 2){
                    continue;
                }

                String key = parts[0].trim();
                int value = Integer.parseInt(parts[1].trim());

                switch (key) {
                    case "minPlayers" -> minPlayers = value;
                    case "maxPlayers" -> maxPlayers = value;
                    case "questionTimer" -> timer = value;
                }
            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public int getMinPlayers(){
        return minPlayers;
    }

    public int getMaxPlayers(){
        return maxPlayers;
    }

    public int getTimer(){
        return timer;
    }
}
