package com.example.codedeeply.model;

public class QuizQuestion {
    public String q;
    public String[] options;
    public int correct;

    public QuizQuestion(String q, String[] o, int c) {
        this.q = q;
        this.options = o;
        this.correct = c;
    }
}
