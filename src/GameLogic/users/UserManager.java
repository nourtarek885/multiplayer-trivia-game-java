package GameLogic.users;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class UserManager {

    private final String FILE_PATH = "src/data/users.txt";

    // Simple hashing (better than plain text)
    private String hashPassword(String password){
        return Integer.toString(password.hashCode());
    }

    public List<String[]> loadUsers(){
        List<String[]> users = new ArrayList<>();

        try {
            File file = new File(FILE_PATH);
            file.getParentFile().mkdirs();
            file.createNewFile();

            try (Stream<String> lines = Files.lines(Paths.get(FILE_PATH))) {
                for (String line : (Iterable<String>) lines::iterator) {

                    if(line.trim().isEmpty()) continue;

                    String[] parts = line.split(",");
                    if(parts.length < 3){
                        continue;
                    }
                    users.add(parts);
                }
            }

        } catch (IOException e){
            e.printStackTrace();
        }

        return users;
    }

    public synchronized String login(String username, String password){

        if(username == null || password == null){
            return "invalid";
        }

        username = username.trim();
        password = hashPassword(password.trim());

        boolean userExists = false;

        List<String[]> users = loadUsers();

        for (String [] parts : users){
            String fileUsername = parts[1].trim();
            String filePassword = parts[2].trim();

            if (fileUsername.equals(username)) {
                userExists = true;

                if (filePassword.equals(password)) {
                    return "200";
                } else {
                    return "401";
                }
            }
        }

        return "404";
    }

    public synchronized String register(String name, String username, String password){

        if(name == null || username == null || password == null){
            return "invalid";
        }

        name = name.trim();
        username = username.trim();
        password = password.trim();

        if(name.isEmpty() || username.isEmpty() || password.isEmpty()){
            return "invalid";
        }

        List<String[]> users = loadUsers();

        for (String [] parts : users){
            if (parts[1].trim().equals(username)) {
                return "taken";
            }
        }

        String hashedPassword = hashPassword(password);
        saveToFile(name, username, hashedPassword);

        return "200";
    }

    public synchronized void saveToFile(String name, String username, String password){
        try {
            File file = new File(FILE_PATH);
            file.getParentFile().mkdirs();
            file.createNewFile();

            try(FileWriter writer = new FileWriter(FILE_PATH, true)) {
                writer.write(name + "," + username + "," + password + System.lineSeparator());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}