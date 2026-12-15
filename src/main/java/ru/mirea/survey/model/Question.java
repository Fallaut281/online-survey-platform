package ru.mirea.survey.model;

public abstract class Question {
    protected final int id;
    protected final int surveyId;
    protected final String text;
    protected final boolean required;
    protected final int position;

    protected Question(int id, int surveyId, String text, boolean required, int position) {
        this.id = id;
        this.surveyId = surveyId;
        this.text = text;
        this.required = required;
        this.position = position;
    }

    public int getId() {
        return id;
    }

    public int getSurveyId() {
        return surveyId;
    }

    public String getText() {
        return text;
    }

    public boolean isRequired() {
        return required;
    }

    public int getPosition() {
        return position;
    }

    public abstract QuestionType getType();
    public abstract boolean isValidStructure();
    public abstract boolean validateAnswer(Object rawAnswer);
}
