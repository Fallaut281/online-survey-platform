package ru.mirea.survey.model;

public class AnswerOption {
    private final int id;
    private final int questionId;
    private final String text;
    private final int position;

    public AnswerOption(int id, int questionId, String text, int position) {
        this.id = id;
        this.questionId = questionId;
        this.text = text;
        this.position = position;
    }

    public int getId() {
        return id;
    }

    public int getQuestionId() {
        return questionId;
    }

    public String getText() {
        return text;
    }

    public int getPosition() {
        return position;
    }
}
