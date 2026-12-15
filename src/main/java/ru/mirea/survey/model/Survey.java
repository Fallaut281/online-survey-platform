package ru.mirea.survey.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Survey extends BaseEntity {
    private final int authorId;
    private final String title;
    private final String description;
    private SurveyStatus status = SurveyStatus.DRAFT;
    private final List<Question> questions = new ArrayList<>();

    public Survey(int id, int authorId, String title, String description) {
        super(id);
        this.authorId = authorId;
        this.title = title;
        this.description = description;
    }

    public void addQuestion(Question q) {
        if (status != SurveyStatus.DRAFT) {
            throw new IllegalStateException("Опрос уже опубликован.");
        }
        questions.add(q);
    }

    public void markPublished() {
        this.status = SurveyStatus.PUBLISHED;
    }

    public int getAuthorId() {
        return authorId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public SurveyStatus getStatus() {
        return status;
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }
}
