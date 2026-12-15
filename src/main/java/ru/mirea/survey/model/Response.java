package ru.mirea.survey.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Response extends BaseEntity {
    private final int surveyId;
    private final int respondentId;
    private final List<ResponseItem> items = new ArrayList<>();

    public Response(int id, int surveyId, int respondentId) {
        super(id);
        this.surveyId = surveyId;
        this.respondentId = respondentId;
    }

    public void addItem(ResponseItem item) {
        items.add(item);
    }

    public int getSurveyId() {
        return surveyId;
    }

    public int getRespondentId() {
        return respondentId;
    }

    public List<ResponseItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
