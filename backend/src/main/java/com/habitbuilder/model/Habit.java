package com.habitbuilder.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(name = "habits")
public class Habit {

    public enum Category {
        CODING,
        HEALTH,
        LEARNING,
        FITNESS,
        MINDFULNESS
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @NotBlank(message = "Habit title is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Category category = Category.CODING;

    @Min(1)
    @Max(7)
    @Column(nullable = false)
    private int targetDaysPerWeek = 5;

    @Column(nullable = false)
    private int currentStreak = 0;

    @Column(nullable = false)
    private int bestStreak = 0;

    @Column(nullable = false)
    private int weeklyCompletions = 0;

    @Column
    private LocalDate lastCompletedDate;

    public Habit() {}

    public Habit(Long userId, String title, Category category, int targetDaysPerWeek,
                 int currentStreak, int bestStreak, int weeklyCompletions, LocalDate lastCompletedDate) {
        this.userId = userId;
        this.title = title;
        this.category = category;
        this.targetDaysPerWeek = targetDaysPerWeek;
        this.currentStreak = currentStreak;
        this.bestStreak = bestStreak;
        this.weeklyCompletions = weeklyCompletions;
        this.lastCompletedDate = lastCompletedDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public int getTargetDaysPerWeek() { return targetDaysPerWeek; }
    public void setTargetDaysPerWeek(int targetDaysPerWeek) { this.targetDaysPerWeek = targetDaysPerWeek; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }

    public int getWeeklyCompletions() { return weeklyCompletions; }
    public void setWeeklyCompletions(int weeklyCompletions) { this.weeklyCompletions = weeklyCompletions; }

    public LocalDate getLastCompletedDate() { return lastCompletedDate; }
    public void setLastCompletedDate(LocalDate lastCompletedDate) { this.lastCompletedDate = lastCompletedDate; }
}
