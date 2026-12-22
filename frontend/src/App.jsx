import React, { useEffect, useState } from 'react';
import {
  CheckCircle2,
  Copy,
  Flame,
  Plus,
  Sparkles,
  Target,
  Trash2,
  TrendingUp,
  UserPlus,
  X,
} from 'lucide-react';
import { api } from './api';

const CATEGORIES = ['CODING', 'LEARNING', 'FITNESS', 'HEALTH', 'MINDFULNESS'];

export default function App() {
  const [users, setUsers] = useState([]);
  const [activeUserId, setActiveUserId] = useState(null);
  const [habits, setHabits] = useState([]);
  const [coach, setCoach] = useState(null);
  const [toast, setToast] = useState('');
  const [error, setError] = useState('');

  const [habitModalOpen, setHabitModalOpen] = useState(false);
  const [habitForm, setHabitForm] = useState({ title: '', category: 'CODING', targetDaysPerWeek: 5 });

  const [userModalOpen, setUserModalOpen] = useState(false);
  const [userForm, setUserForm] = useState({ displayName: '', focusGoal: '', avatarColor: '#0284c7' });

  const loadUsers = async () => {
    try {
      const list = await api.getUsers();
      setUsers(list);
      if (!activeUserId && list.length > 0) {
        setActiveUserId(list[0].id);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const loadUserBoard = async (uid) => {
    if (!uid) return;
    try {
      setError('');
      const [hList, cSummary] = await Promise.all([api.getHabits(uid), api.getCoach(uid)]);
      setHabits(hList);
      setCoach(cSummary);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadUsers();
  }, []);

  useEffect(() => {
    if (activeUserId) loadUserBoard(activeUserId);
  }, [activeUserId]);

  const showToast = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(''), 3000);
  };

  const activeUser = users.find((u) => u.id === activeUserId);
  const todayStr = new Date().toISOString().slice(0, 10);

  const handleToggle = async (habitId) => {
    try {
      await api.toggleToday(habitId);
      loadUserBoard(activeUserId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteHabit = async (habitId) => {
    try {
      await api.deleteHabit(habitId);
      loadUserBoard(activeUserId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleCreateHabit = async (e) => {
    e.preventDefault();
    try {
      await api.createHabit({
        userId: activeUserId,
        title: habitForm.title,
        category: habitForm.category,
        targetDaysPerWeek: Number(habitForm.targetDaysPerWeek),
      });
      setHabitModalOpen(false);
      setHabitForm({ title: '', category: 'CODING', targetDaysPerWeek: 5 });
      showToast('Habit added!');
      loadUserBoard(activeUserId);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    try {
      const created = await api.createUser(userForm);
      setUsers([...users, created]);
      setActiveUserId(created.id);
      setUserModalOpen(false);
      setUserForm({ displayName: '', focusGoal: '', avatarColor: '#0284c7' });
      showToast(`Profile "${created.displayName}" created!`);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleCopyAiContext = async () => {
    if (!coach?.aiPromptContext) return;
    try {
      await navigator.clipboard.writeText(coach.aiPromptContext);
      showToast('Copied AI-friendly JSON context to clipboard!');
    } catch {
      showToast('AI JSON context ready in /api/users/{id}/coach');
    }
  };

  return (
    <div>
      <header className="topbar">
        <div className="brand">
          <div className="brand-icon">H</div>
          <div>
            <h1>HabitBuilder</h1>
            <span>Multi-User AI-Friendly Habit Tracker</span>
          </div>
        </div>
        <div className="user-pills">
          {users.map((u) => (
            <button
              key={u.id}
              className={`user-pill ${u.id === activeUserId ? 'active' : ''}`}
              onClick={() => setActiveUserId(u.id)}
            >
              <span className="avatar-dot" style={{ background: u.avatarColor }} />
              {u.displayName}
            </button>
          ))}
          <button className="user-pill" onClick={() => setUserModalOpen(true)}>
            <UserPlus size={14} />
            Add User
          </button>
        </div>
      </header>

      <main className="container">
        {error && (
          <div style={{ background: '#fee2e2', color: '#dc2626', padding: 12, borderRadius: 10, marginBottom: 16 }}>
            {error}
          </div>
        )}
        {toast && (
          <div style={{ background: '#d1fae5', color: '#059669', padding: 12, borderRadius: 10, marginBottom: 16 }}>
            {toast}
          </div>
        )}

        <section className="coach-card">
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 700, fontSize: '0.95rem' }}>
              <Sparkles size={18} />
              AI Habit Coach {activeUser ? `· ${activeUser.displayName} (${activeUser.focusGoal})` : ''}
            </div>
            <p className="coach-tip">{coach ? coach.coachingTip : 'Loading habit insights...'}</p>
          </div>
          <button className="btn btn-light" onClick={handleCopyAiContext}>
            <Copy size={15} />
            Copy AI Context JSON
          </button>
        </section>

        <section className="kpi-grid">
          <div className="kpi-card">
            <div>
              <div className="kpi-label">Active Habits</div>
              <div className="kpi-value">{coach ? coach.totalHabits : '—'}</div>
            </div>
            <div className="kpi-badge" style={{ background: '#e0e7ff', color: '#4f46e5' }}>
              <Target size={19} />
            </div>
          </div>

          <div className="kpi-card">
            <div>
              <div className="kpi-label">Completed Today</div>
              <div className="kpi-value">{coach ? `${coach.completedToday} / ${coach.totalHabits}` : '—'}</div>
            </div>
            <div className="kpi-badge" style={{ background: '#d1fae5', color: '#059669' }}>
              <CheckCircle2 size={19} />
            </div>
          </div>

          <div className="kpi-card">
            <div>
              <div className="kpi-label">Best Streak</div>
              <div className="kpi-value">{coach ? `${coach.bestStreakOverall} days` : '—'}</div>
            </div>
            <div className="kpi-badge" style={{ background: '#fef3c7', color: '#d97706' }}>
              <Flame size={19} />
            </div>
          </div>

          <div className="kpi-card">
            <div>
              <div className="kpi-label">Weekly Consistency</div>
              <div className="kpi-value">{coach ? `${coach.weeklyConsistencyPct}%` : '—'}</div>
            </div>
            <div className="kpi-badge" style={{ background: '#e0f2fe', color: '#0284c7' }}>
              <TrendingUp size={19} />
            </div>
          </div>
        </section>

        <section className="panel">
          <div className="panel-header">
            <h2 style={{ fontSize: '1.05rem', fontWeight: 700 }}>
              {activeUser ? `${activeUser.displayName}'s Daily Habits` : 'Daily Habits'}
            </h2>
            <button className="btn btn-primary" onClick={() => setHabitModalOpen(true)}>
              <Plus size={16} />
              New Habit
            </button>
          </div>

          <div className="habit-grid">
            {habits.map((h) => {
              const isDoneToday = h.lastCompletedDate === todayStr;
              return (
                <div key={h.id} className={`habit-card ${isDoneToday ? 'done' : ''}`}>
                  <div className="habit-top">
                    <div>
                      <div className="habit-title">{h.title}</div>
                      <span className="cat-chip">{h.category}</span>
                    </div>
                    <button
                      className="btn btn-outline"
                      style={{ padding: '5px 8px', color: '#94a3b8' }}
                      onClick={() => handleDeleteHabit(h.id)}
                      aria-label={`Delete ${h.title}`}
                    >
                      <Trash2 size={14} />
                    </button>
                  </div>

                  <div>
                    <div className="streak-row" style={{ marginBottom: 8 }}>
                      <span>🔥 {h.currentStreak} day streak (Best: {h.bestStreak})</span>
                      <span>{h.weeklyCompletions}/{h.targetDaysPerWeek} this week</span>
                    </div>
                    <div className="week-dots">
                      {Array.from({ length: h.targetDaysPerWeek }).map((_, idx) => (
                        <span key={idx} className={`dot ${idx < h.weeklyCompletions ? 'filled' : ''}`} />
                      ))}
                    </div>
                  </div>

                  <button
                    className={`btn ${isDoneToday ? 'btn-done' : 'btn-primary'}`}
                    onClick={() => handleToggle(h.id)}
                  >
                    <CheckCircle2 size={15} />
                    {isDoneToday ? 'Completed Today' : 'Mark Done Today'}
                  </button>
                </div>
              );
            })}
          </div>
        </section>
      </main>

      {habitModalOpen && (
        <div className="modal-backdrop">
          <div className="modal">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3>Add New Habit</h3>
              <button className="btn btn-outline" onClick={() => setHabitModalOpen(false)}>
                <X size={15} />
              </button>
            </div>
            <form className="form-stack" onSubmit={handleCreateHabit}>
              <div className="field">
                <label>Habit Title</label>
                <input
                  className="input"
                  required
                  value={habitForm.title}
                  onChange={(e) => setHabitForm({ ...habitForm, title: e.target.value })}
                  placeholder="e.g. Solve 2 LeetCode problems"
                />
              </div>
              <div className="field">
                <label>Category</label>
                <select
                  className="select"
                  value={habitForm.category}
                  onChange={(e) => setHabitForm({ ...habitForm, category: e.target.value })}
                >
                  {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
                </select>
              </div>
              <div className="field">
                <label>Weekly Target (Days)</label>
                <input
                  className="input"
                  type="number"
                  min="1"
                  max="7"
                  value={habitForm.targetDaysPerWeek}
                  onChange={(e) => setHabitForm({ ...habitForm, targetDaysPerWeek: e.target.value })}
                />
              </div>
              <button type="submit" className="btn btn-primary">Save Habit</button>
            </form>
          </div>
        </div>
      )}

      {userModalOpen && (
        <div className="modal-backdrop">
          <div className="modal">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3>Create User Profile</h3>
              <button className="btn btn-outline" onClick={() => setUserModalOpen(false)}>
                <X size={15} />
              </button>
            </div>
            <form className="form-stack" onSubmit={handleCreateUser}>
              <div className="field">
                <label>Name</label>
                <input
                  className="input"
                  required
                  value={userForm.displayName}
                  onChange={(e) => setUserForm({ ...userForm, displayName: e.target.value })}
                  placeholder="e.g. Sneha"
                />
              </div>
              <div className="field">
                <label>Primary Goal</label>
                <input
                  className="input"
                  required
                  value={userForm.focusGoal}
                  onChange={(e) => setUserForm({ ...userForm, focusGoal: e.target.value })}
                  placeholder="e.g. Spring Boot Mastery"
                />
              </div>
              <button type="submit" className="btn btn-primary">Create Profile</button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
