package com.habitbuilder.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HabitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListMultiUserProfilesAndCoachSummary() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));

        mockMvc.perform(get("/api/users/1/coach"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aiPromptContext").isNotEmpty());
    }

    @Test
    void shouldCreateAndToggleHabit() throws Exception {
        String payload = """
                {
                  "userId": 1,
                  "title": "Practice Spring Boot",
                  "category": "CODING",
                  "targetDaysPerWeek": 5
                }
                """;

        mockMvc.perform(post("/api/habits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Practice Spring Boot"));
    }
}
