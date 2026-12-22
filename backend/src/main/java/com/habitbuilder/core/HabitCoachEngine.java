package com.habitbuilder.core;

import com.habitbuilder.model.Habit;
import com.habitbuilder.model.UserProfile;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Pure Core Java AI-Friendly Habit Coach & Context Builder.
 * Analyzes habit streaks and weekly targets to generate actionable coaching tips
 * and clean structured JSON summaries ready for external LLM/agent integration.
 */
public final class HabitCoachEngine {

    private HabitCoachEngine() {}

    public record CoachSummary(
            int totalHabits,
            int completedToday,
            int bestStreakOverall,
            int weeklyConsistencyPct,
            String coachingTip,
            String aiPromptContext
    ) {}

    public static CoachSummary analyze(UserProfile user, List<Habit> habits, LocalDate today) {
        if (habits == null || habits.isEmpty()) {
            String tip = "Start small: add 1 keystone habit (e.g., 30 min Core Java practice) to build momentum.";
            String context = String.format("User=%s | Goal=%s | Habits=0 | Status=Needs onboarding",
                    user.getDisplayName(), user.getFocusGoal());
            return new CoachSummary(0, 0, 0, 0, tip, context);
        }

        int total = habits.size();
        int doneToday = (int) habits.stream()
                .filter(h -> today.equals(h.getLastCompletedDate()))
                .count();
        int bestStreak = habits.stream()
                .mapToInt(Habit::getBestStreak)
                .max()
                .orElse(0);

        int totalTarget = habits.stream().mapToInt(Habit::getTargetDaysPerWeek).sum();
        int totalDone = habits.stream().mapToInt(Habit::getWeeklyCompletions).sum();
        int consistency = totalTarget > 0 ? Math.min(100, (int) Math.round((totalDone * 100.0) / totalTarget)) : 0;

        Habit lowestHabit = habits.stream()
                .min(Comparator.comparingDouble(h -> (double) h.getWeeklyCompletions() / Math.max(1, h.getTargetDaysPerWeek())))
                .orElse(habits.get(0));

        Habit topHabit = habits.stream()
                .max(Comparator.comparingInt(Habit::getCurrentStreak))
                .orElse(habits.get(0));

        String tip;
        if (doneToday == total) {
            tip = String.format("100%% daily target hit! Protect your %d-day streak on \"%s\".",
                    topHabit.getCurrentStreak(), topHabit.getTitle());
        } else if (consistency >= 75) {
            tip = String.format("Strong %d%% weekly consistency. Focus next on \"%s\" (%d/%d days this week).",
                    consistency, lowestHabit.getTitle(), lowestHabit.getWeeklyCompletions(), lowestHabit.getTargetDaysPerWeek());
        } else {
            tip = String.format("Priority nudge: \"%s\" is at %d/%d weekly days. Complete it today to boost your %s goal.",
                    lowestHabit.getTitle(), lowestHabit.getWeeklyCompletions(), lowestHabit.getTargetDaysPerWeek(), user.getFocusGoal());
        }

        String aiContext = String.format(
                "{\"user\":\"%s\",\"goal\":\"%s\",\"date\":\"%s\",\"completedToday\":%d,\"totalHabits\":%d,\"weeklyConsistencyPct\":%d,\"topStreakHabit\":\"%s (%d days)\",\"focusHabit\":\"%s\"}",
                user.getDisplayName(), user.getFocusGoal(), today, doneToday, total, consistency,
                topHabit.getTitle(), topHabit.getCurrentStreak(), lowestHabit.getTitle()
        );

        return new CoachSummary(total, doneToday, bestStreak, consistency, tip, aiContext);
    }
}
