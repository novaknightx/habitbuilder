import { render, screen, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import App from './App';

describe('HabitBuilder App', () => {
  it('renders multi-user profiles, coach tip, and habits', async () => {
    global.fetch = vi.fn((url) => {
      if (url.endsWith('/users')) {
        return Promise.resolve({
          ok: true,
          status: 200,
          json: () => Promise.resolve([{ id: 1, displayName: 'Aravind', focusGoal: 'Java Mastery', avatarColor: '#6366f1' }]),
        });
      }
      if (url.includes('/coach')) {
        return Promise.resolve({
          ok: true,
          status: 200,
          json: () =>
            Promise.resolve({
              totalHabits: 1,
              completedToday: 1,
              bestStreakOverall: 12,
              weeklyConsistencyPct: 83,
              coachingTip: 'Strong 83% weekly consistency!',
              aiPromptContext: '{"user":"Aravind"}',
            }),
        });
      }
      return Promise.resolve({
        ok: true,
        status: 200,
        json: () =>
          Promise.resolve([
            {
              id: 1,
              title: 'Solve 2 Core Java problems',
              category: 'CODING',
              targetDaysPerWeek: 6,
              currentStreak: 12,
              bestStreak: 18,
              weeklyCompletions: 5,
              lastCompletedDate: new Date().toISOString().slice(0, 10),
            },
          ]),
      });
    });

    render(<App />);
    expect(screen.getByText(/HabitBuilder/i)).toBeInTheDocument();

    await waitFor(() => {
      expect(screen.getByText(/Solve 2 Core Java problems/i)).toBeInTheDocument();
      expect(screen.getByText(/Strong 83% weekly consistency!/i)).toBeInTheDocument();
    });
  });
});
