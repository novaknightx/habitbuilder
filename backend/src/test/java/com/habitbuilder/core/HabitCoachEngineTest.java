package com.habitbuilder.core;

import com.habitbuilder.model.Habit;
import com.habitbuilder.model.UserProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HabitCoachEngineTest {

    @Test
    void generatesCoachSummaryAndAiJsonContext() {
        UserProfile user = new UserProfile("Aravind", "Java Mastery", "#6366f1");
        LocalDate today = LocalDate.now();
        List<Habit> habits = List.of(
                new Habit(1L, "Core Java Practice", Habit.Category.CODING, 5, 7, 10, 4, today),
                new Habit(1L, "Evening Walk", Habit.Category.FITNESS, 5, 2, 4, 1, today.minusDays(1))
        );

        HabitCoachEngine.CoachSummary summary = HabitCoachEngine.analyze(user, habits, today);
        assertEquals(2, summary.totalHabits());
        assertEquals(1, summary.completedToday());
        assertEquals(10, summary.bestStreakOverall());
        assertTrue(summary.aiPromptContext().contains("\"user\":\"Aravind\""));
        assertTrue(summary.coachingTip().contains("Evening Walk"));
    }
}
