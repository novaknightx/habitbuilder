const API_BASE = '/api';

async function request(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });
  if (!res.ok) {
    let msg = `Request failed (${res.status})`;
    try {
      const err = await res.json();
      if (err.message) msg = err.message;
    } catch {}
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  getUsers: () => request('/users'),
  createUser: (payload) => request('/users', { method: 'POST', body: JSON.stringify(payload) }),
  getHabits: (userId) => request(`/users/${userId}/habits`),
  getCoach: (userId) => request(`/users/${userId}/coach`),
  createHabit: (payload) => request('/habits', { method: 'POST', body: JSON.stringify(payload) }),
  toggleToday: (habitId) => request(`/habits/${habitId}/toggle-today`, { method: 'POST' }),
  deleteHabit: (habitId) => request(`/habits/${habitId}`, { method: 'DELETE' }),
};
