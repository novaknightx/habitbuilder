package com.habitbuilder.service;

import com.habitbuilder.core.HabitCoachEngine;
import com.habitbuilder.model.Habit;
import com.habitbuilder.model.UserProfile;
import com.habitbuilder.repository.HabitRepository;
import com.habitbuilder.repository.UserProfileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class HabitService {

    private final UserProfileRepository userRepository;
    private final HabitRepository habitRepository;

    public HabitService(UserProfileRepository userRepository, HabitRepository habitRepository) {
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    public List<UserProfile> getUsers() {
        return userRepository.findAll();
    }

    public UserProfile getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found: " + userId));
    }

    public UserProfile createUser(UserProfile user) {
        if (user.getAvatarColor() == null || user.getAvatarColor().isBlank()) {
            user.setAvatarColor("#6366f1");
        }
        return userRepository.save(user);
    }

    public List<Habit> getHabits(Long userId) {
        getUser(userId);
        return habitRepository.findByUserIdOrderByIdDesc(userId);
    }

    public Habit createHabit(Habit habit) {
        getUser(habit.getUserId());
        return habitRepository.save(habit);
    }

    public Habit toggleToday(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new IllegalArgumentException("Habit not found: " + habitId));
        LocalDate today = LocalDate.now();

        if (today.equals(habit.getLastCompletedDate())) {
            habit.setLastCompletedDate(today.minusDays(1));
            habit.setCurrentStreak(Math.max(0, habit.getCurrentStreak() - 1));
            habit.setWeeklyCompletions(Math.max(0, habit.getWeeklyCompletions() - 1));
        } else {
            habit.setLastCompletedDate(today);
            habit.setCurrentStreak(habit.getCurrentStreak() + 1);
            habit.setBestStreak(Math.max(habit.getBestStreak(), habit.getCurrentStreak()));
            habit.setWeeklyCompletions(Math.min(7, habit.getWeeklyCompletions() + 1));
        }
        return habitRepository.save(habit);
    }

    public void deleteHabit(Long habitId) {
        if (!habitRepository.existsById(habitId)) {
            throw new IllegalArgumentException("Habit not found: " + habitId);
        }
        habitRepository.deleteById(habitId);
    }

    public HabitCoachEngine.CoachSummary getCoachSummary(Long userId) {
        UserProfile user = getUser(userId);
        List<Habit> habits = habitRepository.findByUserIdOrderByIdDesc(userId);
        return HabitCoachEngine.analyze(user, habits, LocalDate.now());
    }
}
