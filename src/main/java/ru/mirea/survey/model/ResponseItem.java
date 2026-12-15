package ru.mirea.survey.model;

public class ResponseItem {
    private final int questionId;
    private final Integer optionId;
    private final String textAnswer;

    public ResponseItem(int questionId, Integer optionId, String textAnswer) {
        this.questionId = questionId;
        this.optionId = optionId;
        this.textAnswer = textAnswer;
    }

    public int getQuestionId() {
        return questionId;
    }

    public Integer getOptionId() {
        return optionId;
    }

    public String getTextAnswer() {
        return textAnswer;
    }
}
