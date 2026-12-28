package GameLogic.game;

import GameLogic.server.ClientHandler;
import java.util.*;

public class Team {

    private String name;
    private List<ClientHandler> members;
    private int score;
    private String category = "";
    private String difficulty = "";

    public Team(String name){
        this.name = name;
        this.members = new ArrayList<>();
        this.score = 0;
    }

    public void setCategory(String category) {
        this.category = category;
    }
    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    public String getCategory() {
        return category;
    }
    public String getDifficulty() {
        return difficulty;
    }

    public void addMember(ClientHandler player){
        members.add(player);
    }

    public List<ClientHandler> getMembers(){
        return members;
    }

    public String getName(){
        return name;
    }

    public void addScore(int points){
        score += points;
    }

    public int getScore(){
        return score;
    }
}