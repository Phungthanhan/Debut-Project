package org.example.goalinproject.coaching_group.enums;

public enum DifficultyLevel {
    BEGINNER("Cho người mới bắt đầu"),
    INTERMEDIATE("Trình độ trung cấp"),
    ADVANCED("Trình độ nâng cao");

    private final String description;

    DifficultyLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}