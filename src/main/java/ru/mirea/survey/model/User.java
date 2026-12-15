package ru.mirea.survey.model;

public class User extends BaseEntity {
    private final String fullName;
    private final String email;
    private final UserRole role;

    public User(int id, String fullName, String email, UserRole role) {
        super(id);
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }
}
