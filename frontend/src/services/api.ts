import axios from 'axios';

const api = axios.create({ baseURL: '/api' });
api.interceptors.request.use(c => { const t = localStorage.getItem('token'); if (t) c.headers.Authorization = `Bearer ${t}`; return c; });
api.interceptors.response.use(r => r, e => { if (e.response?.status === 401) { localStorage.clear(); window.location.href = '/login'; } return Promise.reject(e); });

export const authApi = {
  login: (email: string, password: string) => api.post('/auth/login', { email, password }),
  register: (fullName: string, email: string, password: string) => api.post('/auth/register', { fullName, email, password }),
};

export const exerciseApi = {
  getAll: () => api.get('/exercises'),
  create: (data: any) => api.post('/exercises', data),
  delete: (id: number) => api.delete(`/exercises/${id}`),
};

export const weeklyPlanApi = {
  getAll: () => api.get('/weekly-plan'),
  save: (data: any) => api.post('/weekly-plan', data),
  delete: (id: number) => api.delete(`/weekly-plan/${id}`),
};

export const workoutApi = {
  getByDate: (date: string) => api.get(`/workouts/date/${date}`),
  getRange: (start: string, end: string) => api.get('/workouts/range', { params: { start, end } }),
  save: (data: any) => api.post('/workouts', data),
};

export const weightApi = {
  getAll: () => api.get('/weight'),
  getRange: (start: string, end: string) => api.get('/weight/range', { params: { start, end } }),
  save: (data: any) => api.post('/weight', data),
  delete: (id: number) => api.delete(`/weight/${id}`),
};

export const exportApi = {
  downloadWeekly: async (weekStart: string) => {
    const res = await api.get('/export/weekly', { params: { weekStart }, responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data]));
    const a = document.createElement('a');
    a.href = url; a.download = `fitness-report-${weekStart}.xlsx`; a.click();
    window.URL.revokeObjectURL(url);
  }
};

export default api;
