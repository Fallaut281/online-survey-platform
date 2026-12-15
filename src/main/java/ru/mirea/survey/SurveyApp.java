package ru.mirea.survey;

import ru.mirea.survey.impl.DefaultSurveyValidator;
import ru.mirea.survey.impl.SurveyService;
import ru.mirea.survey.model.*;

import java.util.List;
import java.util.Map;

public class SurveyApp {
    public static void main(String[] args) {
        SurveyService service = new SurveyService(new DefaultSurveyValidator());
        Survey survey = new Survey(1, 1, "Оценка удобства инструментов разработки", "Опрос ИИТ");

        SingleChoiceQuestion q1 = new SingleChoiceQuestion(1, 1, "Удобна ли среда VS Code?", true, 1);
        q1.addOption(new AnswerOption(1, 1, "Полностью удобна", 1));
        q1.addOption(new AnswerOption(2, 1, "Скорее удобна", 2));
        q1.addOption(new AnswerOption(3, 1, "Требует настройки", 3));

        MultipleChoiceQuestion q2 = new MultipleChoiceQuestion(2, 1, "Используемые вами технологии:", true, 2);
        q2.addOption(new AnswerOption(4, 2, "Python 3", 1));
        q2.addOption(new AnswerOption(5, 2, "Java", 2));
        q2.addOption(new AnswerOption(6, 2, "PostgreSQL", 3));
        q2.addOption(new AnswerOption(7, 2, "Git / GitHub", 4));

        SingleChoiceQuestion q3 = new SingleChoiceQuestion(3, 1, "Планируете ли вы использовать Docker? (необязательный)", false, 3);
        q3.addOption(new AnswerOption(8, 3, "Да, планирую", 1));
        q3.addOption(new AnswerOption(9, 3, "Нет", 2));

        TextQuestion q4 = new TextQuestion(4, 1, "Ваши пожелания по платформе:", false, 4, 500);

        survey.addQuestion(q1);
        survey.addQuestion(q2);
        survey.addQuestion(q3);
        survey.addQuestion(q4);

        service.registerSurvey(survey);
        service.publishSurvey(1);

        service.submitResponse(1, 2, Map.of(1, 1, 2, List.of(4, 6, 7), 3, 8, 4, "Добавить экспорт в CSV."));
        service.submitResponse(1, 3, Map.of(1, 1, 2, List.of(4, 5, 6, 7), 3, 9));

        try {
            service.submitResponse(1, 4, Map.of(1, 4, 2, List.of(4, 7)));
        } catch (IllegalArgumentException ex) {
            System.out.println("Отказ (чужой вариант): " + ex.getMessage() + " | Сессий в БД: " + service.getResponses().size());
        }

        service.submitResponse(1, 4, Map.of(1, 2, 2, List.of(4, 7)));
        service.printStatistics(survey, service.getResponses());
    }
}
