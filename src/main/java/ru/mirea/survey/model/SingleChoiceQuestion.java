package ru.mirea.survey.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SingleChoiceQuestion extends Question {
    private final List<AnswerOption> options = new ArrayList<>();

    public SingleChoiceQuestion(int id, int surveyId, String text, boolean required, int position) {
        super(id, surveyId, text, required, position);
    }

    public void addOption(AnswerOption opt) {
        options.add(opt);
    }

    public List<AnswerOption> getOptions() {
        return Collections.unmodifiableList(options);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.SINGLE_CHOICE;
    }

    @Override
    public boolean isValidStructure() {
        return options.size() >= 2;
    }

    @Override
    public boolean validateAnswer(Object rawAnswer) {
        if (!(rawAnswer instanceof Integer optId)) {
            return false;
        }
        return options.stream().anyMatch(o -> o.getId() == optId);
    }
}
