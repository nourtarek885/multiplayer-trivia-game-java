package lookup.questions;

public class Question {
    private String question;
    private String category;
    private String difficulty;
    private String choiceA;
    private String choiceB;
    private String choiceC;
    private String choiceD;
    private String ans;

    public Question(String question, String category, String difficulty, String choiceA, String choiceB, String choiceC, String choiceD, String ans){
        this.question = question;
        this.category = category;
        this.difficulty = difficulty;
        this.choiceA = choiceA;
        this.choiceB = choiceB;
        this.choiceC = choiceC;
        this.choiceD = choiceD;
        this.ans = ans;
    }

    public String getQuestion(){
        return question;
    }
    public String getCategory(){
        return category;
    }
    public String getDifficulty(){
        return difficulty;
    }
    public String getChoiceA(){
        return choiceA;
    }
    public String getChoiceB(){
        return choiceB;
    }
    public String getChoiceC(){
        return choiceC;
    }
    public String getChoiceD(){
        return choiceD;
    }
    public String getAns(){
        return ans;
    }
}