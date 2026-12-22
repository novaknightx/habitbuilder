package com.habitbuilder.controller;

import com.habitbuilder.core.HabitCoachEngine;
import com.habitbuilder.model.Habit;
import com.habitbuilder.model.UserProfile;
import com.habitbuilder.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HabitController {

    private final HabitService service;

    public HabitController(HabitService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public List<UserProfile> listUsers() {
        return service.getUsers();
    }

    @PostMapping("/users")
    public ResponseEntity<UserProfile> createUser(@Valid @RequestBody UserProfile user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createUser(user));
    }

    @GetMapping("/users/{userId}/habits")
    public List<Habit> listHabits(@PathVariable Long userId) {
        return service.getHabits(userId);
    }

    @GetMapping("/users/{userId}/coach")
    public HabitCoachEngine.CoachSummary getCoachSummary(@PathVariable Long userId) {
        return service.getCoachSummary(userId);
    }

    @PostMapping("/habits")
    public ResponseEntity<Habit> createHabit(@Valid @RequestBody Habit habit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createHabit(habit));
    }

    @PostMapping("/habits/{habitId}/toggle-today")
    public Habit toggleToday(@PathVariable Long habitId) {
        return service.toggleToday(habitId);
    }

    @DeleteMapping("/habits/{habitId}")
    public ResponseEntity<Void> deleteHabit(@PathVariable Long habitId) {
        service.deleteHabit(habitId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArg(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> details = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> details.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "details", details));
    }
}
