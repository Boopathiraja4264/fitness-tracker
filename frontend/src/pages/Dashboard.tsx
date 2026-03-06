import React, { useEffect, useState } from 'react';
import { workoutApi, weightApi, exportApi } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { WorkoutLog, WeightLog } from '../types';

const fmt = (d: Date) => d.toISOString().split('T')[0];

const Dashboard: React.FC = () => {
  const { user } = useAuth();
  const [workouts, setWorkouts] = useState<WorkoutLog[]>([]);
  const [weights, setWeights] = useState<WeightLog[]>([]);
  const [exporting, setExporting] = useState(false);

  const today = new Date();
  const monday = new Date(today);
  monday.setDate(today.getDate() - ((today.getDay() + 6) % 7));
  const sunday = new Date(monday); sunday.setDate(monday.getDate() + 6);

  useEffect(() => {
    workoutApi.getRange(fmt(monday), fmt(sunday)).then(r => setWorkouts(r.data)).catch(() => {});
    weightApi.getAll().then(r => setWeights(r.data)).catch(() => {});
  }, []);

  const workoutDays = workouts.filter(w => w.sets?.length > 0).length;
  const totalSets = workouts.reduce((s, w) => s + (w.sets?.length || 0), 0);
  const latestWeight = weights.length > 0 ? weights[0].weight : null;
  const prevWeight = weights.length > 1 ? weights[1].weight : null;
  const weightChange = latestWeight && prevWeight ? (latestWeight - prevWeight) : null;

  const handleExport = async () => {
    setExporting(true);
    try { await exportApi.downloadWeekly(fmt(monday)); }
    catch (e) { alert('Export failed. Make sure you have workouts logged!'); }
    finally { setExporting(false); }
  };

  const now = new Date();
  const greet = now.getHours() < 12 ? 'Good Morning' : now.getHours() < 17 ? 'Good Afternoon' : 'Good Evening';

  return (
    <div>
      <div className="page-header">
        <div>
          <h2 className="page-title">{greet}, {user?.fullName?.split(' ')[0]} 💪</h2>
          <p style={{ color: 'var(--text-muted)', fontSize: 12, textTransform: 'uppercase', letterSpacing: 1, marginTop: 4 }}>
            {now.toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric' })}
          </p>
        </div>
        <button className="btn export-btn" onClick={handleExport} disabled={exporting}>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          {exporting ? 'Generating...' : 'Export This Week'}
        </button>
      </div>

      <div className="stats-row">
        <div className="stat gold">
          <div className="stat-label">Workouts This Week</div>
          <div className="stat-value gold">{workoutDays} <span style={{ fontSize: 16, color: 'var(--text-muted)' }}>/ 7</span></div>
        </div>
        <div className="stat green">
          <div className="stat-label">Total Sets This Week</div>
          <div className="stat-value green">{totalSets}</div>
        </div>
        <div className="stat blue">
          <div className="stat-label">Current Weight</div>
          <div className="stat-value blue">{latestWeight ? `${latestWeight} kg` : '— kg'}</div>
        </div>
        <div className="stat" style={{ borderBottom: weightChange === null ? '' : weightChange < 0 ? '3px solid var(--green)' : '3px solid var(--red)' }}>
          <div className="stat-label">Weight Change</div>
          <div className="stat-value" style={{ color: weightChange === null ? 'var(--text-muted)' : weightChange < 0 ? 'var(--green)' : 'var(--red)' }}>
            {weightChange !== null ? `${weightChange > 0 ? '+' : ''}${weightChange.toFixed(1)} kg` : '—'}
          </div>
        </div>
      </div>

      {/* This week summary */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div className="card-title">This Week</div>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(7, 1fr)', gap: 8 }}>
          {Array.from({ length: 7 }).map((_, i) => {
            const d = new Date(monday); d.setDate(monday.getDate() + i);
            const ds = fmt(d);
            const w = workouts.find(x => x.date === ds);
            const hasLog = w && w.sets?.length > 0;
            const isToday = fmt(now) === ds;
            return (
              <div key={i} style={{
                textAlign: 'center', padding: '14px 8px',
                background: hasLog ? 'rgba(34,197,94,0.08)' : 'var(--bg-elevated)',
                border: `1px solid ${isToday ? 'var(--accent)' : hasLog ? 'var(--green)' : 'var(--border)'}`,
                borderRadius: 8
              }}>
                <div style={{ fontSize: 11, textTransform: 'uppercase', letterSpacing: 1, color: isToday ? 'var(--accent)' : 'var(--text-muted)', fontWeight: 700 }}>
                  {d.toLocaleDateString('en', { weekday: 'short' })}
                </div>
                <div style={{ fontSize: 18, fontWeight: 800, fontFamily: 'Barlow Condensed', color: hasLog ? 'var(--green)' : isToday ? 'var(--text)' : 'var(--text-muted)', marginTop: 4 }}>
                  {d.getDate()}
                </div>
                <div style={{ marginTop: 6 }}>
                  {hasLog ? '✅' : '⬜'}
                </div>
                {hasLog && <div style={{ fontSize: 10, color: 'var(--green)', marginTop: 2 }}>{w.sets.length} sets</div>}
              </div>
            );
          })}
        </div>
      </div>

      {/* Recent weights */}
      {weights.length > 0 && (
        <div className="card">
          <div className="card-title">Weight (Last 7 Days)</div>
          <div style={{ overflowX: 'auto' }}>
            <table>
              <thead><tr><th>Date</th><th>Weight (kg)</th><th>Change</th><th>Notes</th></tr></thead>
              <tbody>
                {weights.slice(0, 7).map((w, i) => {
                  const prev = weights[i + 1];
                  const change = prev ? w.weight - prev.weight : null;
                  return (
                    <tr key={w.id}>
                      <td>{new Date(w.date).toLocaleDateString()}</td>
                      <td style={{ fontWeight: 700, color: 'var(--text)' }}>{w.weight} kg</td>
                      <td style={{ color: change === null ? '' : change < 0 ? 'var(--green)' : change > 0 ? 'var(--red)' : 'var(--text-sub)' }}>
                        {change !== null ? `${change > 0 ? '+' : ''}${change.toFixed(1)}` : '—'}
                      </td>
                      <td>{w.notes || '—'}</td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default Dashboard;
