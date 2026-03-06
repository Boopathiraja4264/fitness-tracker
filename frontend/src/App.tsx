import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Sidebar from './components/Sidebar';
import Dashboard from './pages/Dashboard';
import WorkoutPage from './pages/WorkoutPage';
import WeightPage from './pages/WeightPage';
import ExercisesPage from './pages/ExercisesPage';
import WeeklyPlanPage from './pages/WeeklyPlanPage';
import AuthPage from './pages/AuthPage';
import './index.css';

const Protected: React.FC = () => {
  const { user, loading } = useAuth();
  if (loading) return <div style={{ display: 'flex', height: '100vh', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)' }}>Loading...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return (
    <div className="app">
      <Sidebar />
      <main className="main">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/workout" element={<WorkoutPage />} />
          <Route path="/weight" element={<WeightPage />} />
          <Route path="/exercises" element={<ExercisesPage />} />
          <Route path="/weekly-plan" element={<WeeklyPlanPage />} />
        </Routes>
      </main>
    </div>
  );
};

const AppRoutes: React.FC = () => {
  const { user } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" replace /> : <AuthPage />} />
      <Route path="/*" element={<Protected />} />
    </Routes>
  );
};

const App: React.FC = () => (
  <AuthProvider><BrowserRouter><AppRoutes /></BrowserRouter></AuthProvider>
);

export default App;
