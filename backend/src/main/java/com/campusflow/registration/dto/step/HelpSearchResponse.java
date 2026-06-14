package com.campusflow.registration.dto.step;

public class HelpSearchResponse {
    private String question;
    private String answer;
    private double similarity;

    public HelpSearchResponse() {}

    public HelpSearchResponse(String question, String answer, double similarity) {
        this.question = question;
        this.answer = answer;
        this.similarity = similarity;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }
}
