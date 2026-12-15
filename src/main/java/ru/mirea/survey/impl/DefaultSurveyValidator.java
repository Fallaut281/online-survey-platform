package ru.mirea.survey.impl;

import ru.mirea.survey.model.*;
import ru.mirea.survey.service.SurveyValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DefaultSurveyValidator implements SurveyValidator {
    @Override
    public void validateForPublish(Survey survey) {
        if (survey == null) {
            throw new IllegalArgumentException("Опрос не найден.");
        }
        if (survey.getStatus() != SurveyStatus.DRAFT) {
            throw new IllegalStateException("Публикация возможна только из статуса DRAFT.");
        }
        if (survey.getQuestions().isEmpty()) {
            throw new IllegalArgumentException("В опросе должен быть хотя бы один вопрос.");
        }
        for (Question q : survey.getQuestions()) {
            if (!q.isValidStructure()) {
                throw new IllegalArgumentException("Некорректная структура вопроса №" + q.getPosition());
            }
        }
    }

    @Override
    public List<ResponseItem> validateAndBuildItems(Survey survey, Map<Integer, Object> rawAnswers) {
        if (survey == null || survey.getStatus() != SurveyStatus.PUBLISHED) {
            throw new IllegalStateException("Опрос недоступен для прохождения.");
        }
        List<ResponseItem> buffer = new ArrayList<>();
        for (Question q : survey.getQuestions()) {
            Object ans = rawAnswers.get(q.getId());
            boolean isEmpty = (ans == null)
                    || (ans instanceof String s && s.isBlank())
                    || (ans instanceof List<?> l && l.isEmpty());
            if (isEmpty) {
                if (q.isRequired()) {
                    throw new IllegalArgumentException("Пропущен обязательный вопрос №" + q.getPosition());
                }
                continue;
            }
            if (!q.validateAnswer(ans)) {
                throw new IllegalArgumentException("Некорректный ответ или чужой вариант в вопросе №" + q.getPosition());
            }
            if (q.getType() == QuestionType.SINGLE_CHOICE) {
                buffer.add(new ResponseItem(q.getId(), (Integer) ans, null));
            } else if (q.getType() == QuestionType.MULTIPLE_CHOICE) {
                for (Object oid : (List<?>) ans) {
                    buffer.add(new ResponseItem(q.getId(), (Integer) oid, null));
                }
            } else {
                buffer.add(new ResponseItem(q.getId(), null, ((String) ans).trim()));
            }
        }
        return buffer;
    }
}
