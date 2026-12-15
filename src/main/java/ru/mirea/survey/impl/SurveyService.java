package ru.mirea.survey.impl;

import ru.mirea.survey.model.*;
import ru.mirea.survey.service.StatisticsCalculator;
import ru.mirea.survey.service.SurveyValidator;

import java.util.*;

public class SurveyService implements StatisticsCalculator {
    private final Map<Integer, Survey> surveys = new LinkedHashMap<>();
    private final List<Response> responses = new ArrayList<>();
    private final SurveyValidator validator;
    private int responseSeq = 1;

    public SurveyService(SurveyValidator validator) {
        this.validator = validator;
    }

    public void registerSurvey(Survey survey) {
        surveys.put(survey.getId(), survey);
    }

    public void publishSurvey(int surveyId) {
        Survey s = surveys.get(surveyId);
        validator.validateForPublish(s);
        s.markPublished();
        System.out.println("Опрос «" + s.getTitle() + "» опубликован (Java OOP).");
    }

    public Response submitResponse(int surveyId, int respondentId, Map<Integer, Object> answers) {
        Survey s = surveys.get(surveyId);
        boolean alreadySubmitted = responses.stream()
                .anyMatch(r -> r.getSurveyId() == surveyId && r.getRespondentId() == respondentId);
        if (alreadySubmitted) {
            throw new IllegalStateException("Повторная отправка анкеты респондентом ID=" + respondentId + " запрещена.");
        }
        List<ResponseItem> items = validator.validateAndBuildItems(s, answers);
        Response response = new Response(responseSeq++, surveyId, respondentId);
        items.forEach(response::addItem);
        responses.add(response);
        System.out.println("Сессия №" + response.getId() + " от респондента ID=" + respondentId + " сохранена.");
        return response;
    }

    @Override
    public void printStatistics(Survey survey, List<Response> allResponses) {
        List<Response> target = allResponses.stream()
                .filter(r -> r.getSurveyId() == survey.getId()).toList();
        System.out.println("\nСтатистический отчёт (Java): «" + survey.getTitle()
                + "» (Всего участников N = " + target.size() + ")");

        for (Question q : survey.getQuestions()) {
            long answeredRespondents = target.stream()
                    .filter(r -> r.getItems().stream().anyMatch(it -> it.getQuestionId() == q.getId()))
                    .count();
            System.out.println("Вопрос " + q.getPosition() + ": " + q.getText()
                    + " [ответили M_q = " + answeredRespondents + " чел.]");

            if (q instanceof SingleChoiceQuestion scq) {
                printOptionStats(scq.getOptions(), target, q.getId(), answeredRespondents);
            } else if (q instanceof MultipleChoiceQuestion mcq) {
                printOptionStats(mcq.getOptions(), target, q.getId(), answeredRespondents);
            } else {
                target.stream().flatMap(r -> r.getItems().stream())
                        .filter(it -> it.getQuestionId() == q.getId() && it.getTextAnswer() != null)
                        .forEach(it -> System.out.println("  * «" + it.getTextAnswer() + "»"));
            }
        }
    }

    public double calculateOptionPercentage(int surveyId, int questionId, int optionId) {
        List<Response> target = responses.stream().filter(r -> r.getSurveyId() == surveyId).toList();
        long mq = target.stream()
                .filter(r -> r.getItems().stream().anyMatch(it -> it.getQuestionId() == questionId))
                .count();
        if (mq == 0) {
            return 0.0;
        }
        long count = target.stream().flatMap(r -> r.getItems().stream())
                .filter(it -> it.getQuestionId() == questionId && Objects.equals(it.getOptionId(), optionId))
                .count();
        return Math.round((count * 10000.0 / mq)) / 100.0;
    }

    private void printOptionStats(List<AnswerOption> options, List<Response> target, int qid, long mq) {
        for (AnswerOption opt : options) {
            long count = target.stream().flatMap(r -> r.getItems().stream())
                    .filter(it -> it.getQuestionId() == qid && Objects.equals(it.getOptionId(), opt.getId()))
                    .count();
            double pct = (mq > 0) ? Math.round((count * 10000.0 / mq)) / 100.0 : 0.0;
            System.out.println("  - " + opt.getText() + ": " + count + " чел. (" + pct + "%)");
        }
    }

    public List<Response> getResponses() {
        return Collections.unmodifiableList(responses);
    }
}
