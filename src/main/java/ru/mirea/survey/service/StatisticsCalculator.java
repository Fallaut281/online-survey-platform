package ru.mirea.survey.service;

import ru.mirea.survey.model.Response;
import ru.mirea.survey.model.Survey;
import java.util.List;

public interface StatisticsCalculator {
    void printStatistics(Survey survey, List<Response> surveyResponses);
}
