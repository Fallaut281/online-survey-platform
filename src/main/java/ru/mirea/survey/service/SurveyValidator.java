package ru.mirea.survey.service;

import ru.mirea.survey.model.ResponseItem;
import ru.mirea.survey.model.Survey;
import java.util.List;
import java.util.Map;

public interface SurveyValidator {
    void validateForPublish(Survey survey);
    List<ResponseItem> validateAndBuildItems(Survey survey, Map<Integer, Object> rawAnswers);
}
