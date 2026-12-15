package ru.mirea.survey.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MultipleChoiceQuestion extends Question {
    private final List<AnswerOption> options = new ArrayList<>();

    public MultipleChoiceQuestion(int id, int surveyId, String text, boolean required, int position) {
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
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    public boolean isValidStructure() {
        return options.size() >= 2;
    }

    @Override
    public boolean validateAnswer(Object rawAnswer) {
        if (!(rawAnswer instanceof List<?> list) || list.isEmpty()) {
            return false;
        }
        Set<Integer> validIds = options.stream().map(AnswerOption::getId).collect(Collectors.toSet());
        Set<Integer> uniqueSelected = new HashSet<>();
        for (Object item : list) {
            if (!(item instanceof Integer optId) || !validIds.contains(optId) || !uniqueSelected.add(optId)) {
                return false;
            }
        }
        return true;
    }
}
