package models;

/**
 * Question model class representing a question in a quiz
 * Supports multiple choice questions with 4 options
 */
public class Question {
    
    private int questionId;
    private int quizId;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer; // A, B, C, or D
    private String explanation; // Optional explanation for the answer
    private int points; // Points awarded for correct answer
    
    // Default constructor
    public Question() {}
    
    // Constructor for new question creation
    public Question(int quizId, String questionText, String optionA, String optionB,
                   String optionC, String optionD, String correctAnswer, String explanation, int points) {
        this.quizId = quizId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer.toUpperCase();
        this.explanation = explanation;
        this.points = points;
    }
    
    // Constructor with all fields (for database retrieval)
    public Question(int questionId, int quizId, String questionText, String optionA,
                   String optionB, String optionC, String optionD, String correctAnswer,
                   String explanation, int points) {
        this.questionId = questionId;
        this.quizId = quizId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.points = points;
    }
    
    // Getters and Setters
    public int getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }
    
    public int getQuizId() {
        return quizId;
    }
    
    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }
    
    public String getOptionA() {
        return optionA;
    }
    
    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }
    
    public String getOptionB() {
        return optionB;
    }
    
    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }
    
    public String getOptionC() {
        return optionC;
    }
    
    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }
    
    public String getOptionD() {
        return optionD;
    }
    
    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }
    
    public String getCorrectAnswer() {
        return correctAnswer;
    }
    
    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer.toUpperCase();
    }
    
    public String getExplanation() {
        return explanation;
    }
    
    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
    
    public int getPoints() {
        return points;
    }
    
    public void setPoints(int points) {
        this.points = points;
    }
    
    @Override
    public String toString() {
        return "Question{" +
                "questionId=" + questionId +
                ", quizId=" + quizId +
                ", questionText='" + questionText + '\'' +
                ", correctAnswer='" + correctAnswer + '\'' +
                ", points=" + points +
                '}';
    }
    
    /**
     * Display question with options for quiz taking
     */
    public void displayQuestion() {
        System.out.println("\nQuestion: " + questionText);
        System.out.println("A) " + optionA);
        System.out.println("B) " + optionB);
        System.out.println("C) " + optionC);
        System.out.println("D) " + optionD);
        System.out.println("Points: " + points);
    }
    
    /**
     * Display question with correct answer and explanation (for review)
     */
    public void displayQuestionWithAnswer() {
        displayQuestion();
        System.out.println("Correct Answer: " + correctAnswer);
        if (explanation != null && !explanation.trim().isEmpty()) {
            System.out.println("Explanation: " + explanation);
        }
    }
    
    /**
     * Check if the provided answer is correct
     * @param userAnswer The user's answer (A, B, C, or D)
     * @return true if correct, false otherwise
     */
    public boolean isCorrectAnswer(String userAnswer) {
        if (userAnswer == null) return false;
        return correctAnswer.equalsIgnoreCase(userAnswer.trim());
    }
    
    /**
     * Get the option text for a given option letter
     * @param option The option letter (A, B, C, or D)
     * @return The option text
     */
    public String getOptionText(String option) {
        if (option == null) return "";
        
        switch (option.toUpperCase()) {
            case "A": return optionA;
            case "B": return optionB;
            case "C": return optionC;
            case "D": return optionD;
            default: return "";
        }
    }
}
