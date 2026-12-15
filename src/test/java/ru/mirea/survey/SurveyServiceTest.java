package ru.mirea.survey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mirea.survey.impl.DefaultSurveyValidator;
import ru.mirea.survey.impl.SurveyService;
import ru.mirea.survey.model.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SurveyServiceTest {
    private SurveyService service;
    private Survey survey;

    @BeforeEach
    void setUp() {
        service = new SurveyService(new DefaultSurveyValidator());
        survey = new Survey(1, 1, "Опрос ИИТ", "Тестовая анкета");

        SingleChoiceQuestion q1 = new SingleChoiceQuestion(1, 1, "VS Code?", true, 1);
        q1.addOption(new AnswerOption(1, 1, "Да", 1));
        q1.addOption(new AnswerOption(2, 1, "Нет", 2));

        MultipleChoiceQuestion q2 = new MultipleChoiceQuestion(2, 1, "Стек:", true, 2);
        q2.addOption(new AnswerOption(3, 2, "Python", 1));
        q2.addOption(new AnswerOption(4, 2, "Java", 2));

        SingleChoiceQuestion q3 = new SingleChoiceQuestion(3, 1, "Docker? (опц.)", false, 3);
        q3.addOption(new AnswerOption(5, 3, "Да", 1));
        q3.addOption(new AnswerOption(6, 3, "Нет", 2));

        survey.addQuestion(q1);
        survey.addQuestion(q2);
        survey.addQuestion(q3);
        service.registerSurvey(survey);
    }

    @Test
    void testT01PublishEmptySurveyFails() {
        Survey empty = new Survey(2, 1, "Пустой", "");
        service.registerSurvey(empty);
        assertThrows(IllegalArgumentException.class, () -> service.publishSurvey(2));
        assertEquals(SurveyStatus.DRAFT, empty.getStatus());
    }

    @Test
    void testT02PublishSingleOptionFails() {
        Survey invalid = new Survey(3, 1, "Невалидный", "");
        SingleChoiceQuestion q = new SingleChoiceQuestion(10, 3, "1 вариант", true, 1);
        q.addOption(new AnswerOption(100, 10, "Один", 1));
        invalid.addQuestion(q);
        service.registerSurvey(invalid);
        assertThrows(IllegalArgumentException.class, () -> service.publishSurvey(3));
    }

    @Test
    void testT03PublishValidSurveySucceeds() {
        service.publishSurvey(1);
        assertEquals(SurveyStatus.PUBLISHED, survey.getStatus());
    }

    @Test
    void testT04SubmitToDraftFails() {
        assertThrows(IllegalStateException.class,
                () -> service.submitResponse(1, 10, Map.of(1, 1, 2, List.of(3))));
        assertEquals(0, service.getResponses().size());
    }

    @Test
    void testT05MissingRequiredFails() {
        service.publishSurvey(1);
        assertThrows(IllegalArgumentException.class,
                () -> service.submitResponse(1, 10, Map.of(1, 1)));
        assertEquals(0, service.getResponses().size());
    }

    @Test
    void testT06CrossQuestionOptionRejectedAtomically() {
        service.publishSurvey(1);
        int before = service.getResponses().size();
        assertThrows(IllegalArgumentException.class,
                () -> service.submitResponse(1, 10, Map.of(1, 3, 2, List.of(3, 4))));
        assertEquals(before, service.getResponses().size());
    }

    @Test
    void testT07DuplicateMultipleChoiceOptionFails() {
        service.publishSurvey(1);
        assertThrows(IllegalArgumentException.class,
                () -> service.submitResponse(1, 10, Map.of(1, 1, 2, List.of(3, 3))));
    }

    @Test
    void testT08DuplicateSubmissionBySameRespondentFails() {
        service.publishSurvey(1);
        service.submitResponse(1, 10, Map.of(1, 1, 2, List.of(3)));
        assertThrows(IllegalStateException.class,
                () -> service.submitResponse(1, 10, Map.of(1, 2, 2, List.of(4))));
        assertEquals(1, service.getResponses().size());
    }

    @Test
    void testT09OptionalQuestionCanBeSkipped() {
        service.publishSurvey(1);
        assertDoesNotThrow(() -> service.submitResponse(1, 10, Map.of(1, 1, 2, List.of(3))));
        assertEquals(1, service.getResponses().size());
    }

    @Test
    void testT10StatisticsZeroRespondents() {
        service.publishSurvey(1);
        assertEquals(0.0, service.calculateOptionPercentage(1, 1, 1));
    }

    @Test
    void testT11OptionalDenominatorMq() {
        service.publishSurvey(1);
        service.submitResponse(1, 10, Map.of(1, 1, 2, List.of(3), 3, 5));
        service.submitResponse(1, 11, Map.of(1, 1, 2, List.of(4), 3, 6));
        service.submitResponse(1, 12, Map.of(1, 2, 2, List.of(3)));
        assertEquals(50.0, service.calculateOptionPercentage(1, 3, 5));
        assertEquals(50.0, service.calculateOptionPercentage(1, 3, 6));
    }

    @Test
    void testT12EditPublishedSurveyRaises() {
        service.publishSurvey(1);
        assertThrows(IllegalStateException.class,
                () -> survey.addQuestion(new TextQuestion(99, 1, "Новый", false, 4, 200)));
    }
}
