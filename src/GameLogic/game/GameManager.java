package GameLogic.game;

import GameLogic.server.ClientHandler;

import java.time.chrono.ThaiBuddhistEra;
import java.util.*;

public class GameManager {

    private List<ClientHandler> waitingPublic = new ArrayList<>();

    
    private Map<String, Team> waitingTeams = new HashMap<>();
    private List<Team> readyTeams = new ArrayList<>();

    private Map<String, List<Team>> compatibleQueues = new HashMap<>();

    // ===== PUBLIC ROOM =====
    public synchronized void joinPublicRoom(ClientHandler player){

        waitingPublic.add(player);
        player.sendMessage("You joined public queue (" + waitingPublic.size() + "/4)");

        if(waitingPublic.size() == 4){

            GameRoom room = new GameRoom();

            for(ClientHandler p : waitingPublic){
                room.addPlayer(p);
                p.setRoom(room);
            }

            waitingPublic.clear();

            room.startGameSafe(this);
        }
    }

    // ===== TEAMS =====
    public synchronized void addTeam(String teamName, ClientHandler player){

        Team team;

        if(waitingTeams.containsKey(teamName)){
            team = waitingTeams.get(teamName);
        } else {
            team = new Team(teamName);
            specifyRoom(player, team);
            waitingTeams.put(teamName, team);

        }

        team.addMember(player);
        player.sendMessage("Joined team " + teamName + " (" + team.getMembers().size() + "/2)");

        if(team.getMembers().size() == 2){
            if (team.getMembers().size() == 2) {
            waitingTeams.remove(teamName);
            matchTeams(team); // Try to find a match
        }
        }

        if(readyTeams.size() >= 2){
            matchTeams(team);
        }
    }

    private void matchTeams(Team newTeam) {
        String cat = newTeam.getCategory(); 
        String dif = newTeam.getDifficulty();
        boolean found = false;

        Team foundTeam = null;
        for(Team team: readyTeams)
        {
            if(team.getCategory().equals(cat) && team.getDifficulty().equals(dif))
            {
                found = true;
                foundTeam = team;
                
            }
        }
        if(!found)
        {
            readyTeams.add(newTeam);
        }
        else
        {
            readyTeams.remove(foundTeam);
            startTeamGame(foundTeam, newTeam, cat, dif);
        }
    
}

    private void specifyRoom(ClientHandler player, Team team)
    {
        player.getOutput().println("Category / Difficulty");
            String selection = player.getInput().nextLine();
            if(selection.equalsIgnoreCase("category"))
            {

                if(selection.equalsIgnoreCase("category"))
                {
                    player.getOutput().println("Enter category: ");
                    String category = player.getInput().nextLine();
                    team.setCategory(category);

                }
                else if(selection.equalsIgnoreCase("difficulty"))
                {

                    player.getOutput().println("Enter difficulty: ");
                    String difficulty = player.getInput().nextLine();
                    team.setDifficulty(difficulty);
                }
            }
    }

    private void startTeamGame(Team t1, Team t2, String category, String difficulty){

        GameRoom room = new GameRoom();
        room.setRoomCategory(category);
        room.setRoomDifficulty(difficulty);

        for(ClientHandler p : t1.getMembers()){
            room.addPlayer(p);
            room.assignTeam(p, t1);
            p.setRoom(room);
        }

        for(ClientHandler p : t2.getMembers()){
            room.addPlayer(p);
            room.assignTeam(p, t2);
            p.setRoom(room);
        }

        // Thread myThread = new Thread(room::startGame);
        // myThread.start();
        room.startGameSafe(this);
    }

    public void removeRoom(GameRoom room){}
}