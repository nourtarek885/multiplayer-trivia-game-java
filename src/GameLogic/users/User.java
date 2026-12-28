package GameLogic.users;

import java.util.*;

public class User {

    private String name;
    private String username;
    private String password;
    private List<Integer> scoreHistory;

    public User(String name, String username, String password){
        this.name = name;
        this.username = username;
        this.password = password;
        this.scoreHistory = Collections.synchronizedList(new ArrayList<>());
    }

    public String getName(){
        return name;
    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public List<Integer> getScoreHistory(){
        return scoreHistory;
    }

    public void addScore(int score){
        scoreHistory.add(score);
    }
}