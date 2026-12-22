package com.habitbuilder.config;

import com.habitbuilder.model.Habit;
import com.habitbuilder.model.UserProfile;
import com.habitbuilder.repository.HabitRepository;
import com.habitbuilder.repository.UserProfileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserProfileRepository userRepository;
    private final HabitRepository habitRepository;

    public DataSeeder(UserProfileRepository userRepository, HabitRepository habitRepository) {
        this.userRepository = userRepository;
        this.habitRepository = habitRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        UserProfile u1 = userRepository.save(new UserProfile("Aravind", "Full Stack Java Mastery", "#6366f1"));
        UserProfile u2 = userRepository.save(new UserProfile("Priya", "UI/UX & Product Focus", "#059669"));
        UserProfile u3 = userRepository.save(new UserProfile("Rohan", "Daily Fitness & Reading", "#0284c7"));

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        habitRepository.saveAll(List.of(
                new Habit(u1.getId(), "Solve 2 Core Java / DSA problems", Habit.Category.CODING, 6, 12, 18, 5, today),
                new Habit(u1.getId(), "Build Spring Boot + React features", Habit.Category.CODING, 5, 6, 10, 4, today),
                new Habit(u1.getId(), "Read system design notes (20 min)", Habit.Category.LEARNING, 5, 4, 9, 3, yesterday),
                new Habit(u1.getId(), "30-minute evening workout", Habit.Category.FITNESS, 5, 3, 7, 2, yesterday),

                new Habit(u2.getId(), "Review React UI accessibility", Habit.Category.CODING, 5, 8, 14, 5, today),
                new Habit(u2.getId(), "10-minute morning mindfulness", Habit.Category.MINDFULNESS, 7, 15, 15, 6, today),

                new Habit(u3.getId(), "5 km morning run", Habit.Category.FITNESS, 4, 5, 11, 3, today),
                new Habit(u3.getId(), "Hydrate 3L water", Habit.Category.HEALTH, 7, 9, 12, 5, yesterday)
        ));
    }
}
