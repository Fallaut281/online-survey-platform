package ru.mirea.survey.model;

public class TextQuestion extends Question {
    private final int maxLength;

    public TextQuestion(int id, int surveyId, String text, boolean required, int position, int maxLength) {
        super(id, surveyId, text, required, position);
        this.maxLength = maxLength;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TEXT;
    }

    @Override
    public boolean isValidStructure() {
        return text != null && !text.isBlank();
    }

    @Override
    public boolean validateAnswer(Object rawAnswer) {
        return (rawAnswer instanceof String s) && !s.isBlank() && s.length() <= maxLength;
    }
}
