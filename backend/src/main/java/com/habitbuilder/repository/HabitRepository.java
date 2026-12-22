package com.habitbuilder.repository;

import com.habitbuilder.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findByUserIdOrderByIdDesc(Long userId);
}
