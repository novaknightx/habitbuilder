# HabitBuilder — Multi-User AI-Friendly Habit Tracking Web App

![Java](https://img.shields.io/badge/Core%20Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-6DB33F?style=for-the-badge&logo=springboot)
![React](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react)
![Tests](https://img.shields.io/badge/Tests-Passing-brightgreen?style=for-the-badge)

**HabitBuilder** is a multi-user, AI-friendly habit tracking web application built with **Core Java 21**, **Spring Boot 3**, **React 18**, and **H2 SQL**. Users can switch or create profiles, track daily habits and streaks, view weekly progress bars, get coaching tips, and export structured JSON context directly for AI assistants and agents.

---

## Live Application Previews

### 1. Multi-User Habit Board & AI Coach Dashboard
![HabitBuilder Dashboard](docs/images/habitbuilder-dashboard.png)

### 2. OpenAPI / Swagger REST Documentation
![HabitBuilder Swagger Docs](docs/images/habitbuilder-swagger.png)

---

## Key Features

- **Multi-User Profile Switcher:** Switch between profiles (`Aravind`, `Priya`, `Rohan`) or add new users with custom focus goals.
- **Core Java AI Habit Coach (`HabitCoachEngine.java`):** Calculates daily completion, best streaks, weekly consistency %, and generates personalized nudges plus a structured `aiPromptContext` JSON payload for LLMs.
- **One-Click Daily Check-Ins:** Toggle habits completed today with live streak and weekly dot progress updates.
- **One-Click AI Context Export:** Copy structured habit telemetry JSON straight from the UI for use in ChatGPT, Claude, or local agents.
- **Tested & CI-Ready:** Automated JUnit 5 + MockMvc backend tests, Vitest frontend tests, and GitHub Actions CI.

---

## Quick Start

```bash
# 1. Start Spring Boot Backend (port 8082)
cd backend
mvn spring-boot:run

# 2. Start React Frontend (port 5175)
cd frontend
npm install
npm run dev
```
Open `http://localhost:5175` (API Docs at `http://localhost:8082/swagger-ui.html`).

---

## Author
**Dude Aravind** — [GitHub](https://github.com/novaknightx) · [Portfolio](https://novaknightx.github.io/dude-profile)
