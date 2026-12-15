package ru.mirea.survey.model;

import java.time.LocalDateTime;

public abstract class BaseEntity {
    protected final int id;
    protected final LocalDateTime createdAt;

    protected BaseEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
