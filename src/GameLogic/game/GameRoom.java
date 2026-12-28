package GameLogic.game;

import GameLogic.scores.ScoreManager;
import GameLogic.server.ClientHandler;
import GameLogic.network.LookupClient;
import GameLogic.server.GameServer;
import lookup.questions.Question;

import java.util.*;

public class GameRoom {

    private int roomId;
    private List<ClientHandler> players;
    private static int count = 1;

    private LookupClient lookupClient = new LookupClient();

    private Map<ClientHandler, Integer> scores;
    private Map<ClientHandler, String> answers;
    private Map<ClientHandler, Integer> incorrect;

    private volatile boolean questionActive;
    private Question currentQuestion;
    private volatile boolean gameStarted = false;

    private String roomCategory = "";
    private String roomDifficulty = "";

    private Set<String> usedQuestions = new HashSet<>();
    private Map<ClientHandler, Team> playerTeams = Collections.synchronizedMap(new HashMap<>());

    public GameRoom(){
        synchronized (GameRoom.class){
            roomId = count++;
        }

        players = Collections.synchronizedList(new ArrayList<>());
        scores = Collections.synchronizedMap(new HashMap<>());
        answers = Collections.synchronizedMap(new HashMap<>());
        incorrect = Collections.synchronizedMap(new HashMap<>());
    }

    public int getScore(String difficulty)
    {
        if(difficulty == "easy")
            {
                return 1;
            } 
        else if(difficulty == "medium") 
            return 2;
        else 
            return 3;
    }

    public synchronized void addPlayer(ClientHandler player){
        if(gameStarted){
            player.sendMessage("Game already started. Cannot join.");
            return;
        }

        players.add(player);
        player.sendMessage("You joined Room " + roomId);

        scores.put(player,0);
        incorrect.put(player,0);

        broadcast("Players in room: " + players.size() + "/" + GameServer.gameConfig.getMaxPlayers());

        if(players.size() == GameServer.gameConfig.getMaxPlayers()){
            startGameSafe(GameServer.getGameManager());
        }
    }

    public List<ClientHandler> getPlayers() {
        return players;
    }

    public boolean isGameStarted(){
        return gameStarted;
    }

    public void startGameSafe(GameManager manager){
        synchronized (this){
            if(gameStarted) return;
            gameStarted = true;
        }

        new Thread(() -> {
            startGame();
            manager.removeRoom(this);
        }).start();
    }

    public void startGame(){

        broadcast("Game starting...");

        for (int i = 0; i < 5; i++){

            if(players.isEmpty()){
                endGame();
                return;
            }

            currentQuestion = getQuestion();
            if(currentQuestion == null) break;

            askQuestion(i, currentQuestion);
            runTimer();
            evaluateAnswers(currentQuestion);
        }

        endGame();
    }

    private Question getQuestion(){

        Question q = null;
        int attempts = 0;

        while(attempts < 10){
            attempts++;

            if(!roomCategory.equals("")){
                q = lookupClient.requestByCategory(roomCategory);
            }
            else if(!roomDifficulty.equals("")){
                q = lookupClient.requestByDifficulty(roomDifficulty);
            }
            else{
                q = lookupClient.requestRandom();
            }

            if(q != null && !usedQuestions.contains(q.getQuestion())){
                usedQuestions.add(q.getQuestion());
                return q;
            }
        }

        return null;
    }

    private void askQuestion(int index, Question q){

        questionActive = true;
        synchronized (answers){
            answers.clear();
        }

        broadcast("\nQuestion " + (index+1) + ": " + q.getQuestion());
        broadcast("A) " + q.getChoiceA());
        broadcast("B) " + q.getChoiceB());
        broadcast("C) " + q.getChoiceC());
        broadcast("D) " + q.getChoiceD());
        broadcast("You have " + GameServer.gameConfig.getTimer() + " sec.");
    }

    private void runTimer(){

        int timer = GameServer.gameConfig.getTimer();

        while(timer > 0){
            if(questionActive)
            {
                try { Thread.sleep(1000); } catch (InterruptedException e){ Thread.currentThread().interrupt(); }
                timer--;

                if(timer == 10 || timer == 5){
                    broadcast("\n" + timer + " seconds left!");
                }
            }
            else
            {
                return;
            }
            
        }

        try { Thread.sleep(2000); } catch (InterruptedException e){ Thread.currentThread().interrupt(); }

        questionActive = false;
        broadcast("Time's up.");
    }

    private void evaluateAnswers(Question q){

        Set<String> evaluatedTeams = new HashSet<>();
        List<ClientHandler> snapshot;
        synchronized (players){
            snapshot = new ArrayList<>(players);
        }

        Map<ClientHandler, String> answerSnapshot;
        synchronized (answers){
            answerSnapshot = new HashMap<>(answers);
        }

        for(ClientHandler p : snapshot){

            String ans = answerSnapshot.get(p);

            if(ans != null && ans.equalsIgnoreCase(q.getAns())){
                scores.put(p, scores.get(p) + getScore(q.getDifficulty()));

                if(playerTeams.containsKey(p) && !evaluatedTeams.contains(playerTeams.get(p).getName())){
                
                    playerTeams.get(p).addScore(1);
                    evaluatedTeams.add(playerTeams.get(p).getName());
                    
                    
                }

                p.sendMessage("Correct!");
            } else {
                incorrect.put(p, incorrect.get(p) + 1);
                p.sendMessage("Wrong!");
            }
        }

        broadcast("Correct Answer: " + q.getAns());

        for(ClientHandler p : snapshot){
            broadcast(p.getUsername() + " Correct: " + scores.get(p) + " Incorrect: " + incorrect.get(p));
        }

        Set<Team> uniqueTeams = new HashSet<>(playerTeams.values());
        for(Team t : uniqueTeams){
            broadcast("Team " + t.getName() + " Score: " + t.getScore());
        }
    }

    private void endGame(){

        ScoreManager scoreManager = new ScoreManager();

        for(ClientHandler p : players){
            scoreManager.saveToFile(p.getUsername(), String.valueOf(scores.get(p)));
        }

        synchronized (this){
            for(ClientHandler p : players){
                p.setRoom(null);
                p.sendMessage("END");
            }
            players.clear();
        }

    }

    public void broadcast(String message){
        synchronized (players){
            for(ClientHandler player : players){
                player.sendMessage(message);
            }
        }
    }

    public synchronized void submitAnswer(ClientHandler player, String answer){

        if(!players.contains(player)) return;

        if(!questionActive){
            player.sendMessage("Too late!");
            return;
        }

        if(answers.containsKey(player)){
            player.sendMessage("Already answered!");
            return;
        }

        answers.put(player, answer.trim().toUpperCase());
        player.sendMessage("Answer received!");
        if(answer.equals(currentQuestion.getAns()))
        {
            questionActive = false;
        }
    }

    public void assignTeam(ClientHandler player, Team team){
        playerTeams.put(player, team);
    }
    public void setRoomCategory(String category) {
        this.roomCategory = category;
    }

    public void setRoomDifficulty(String difficulty) {
        this.roomDifficulty = difficulty;
    }
}