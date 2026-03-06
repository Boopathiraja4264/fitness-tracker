import React, { useEffect, useState } from 'react';
import { workoutApi, exerciseApi, weeklyPlanApi } from '../services/api';
import { Exercise, WorkoutLog, ExerciseSet, WeeklyPlan } from '../types';

const fmt = (d: Date) => d.toISOString().split('T')[0];
const addDays = (d: Date, n: number) => { const r = new Date(d); r.setDate(d.getDate() + n); return r; };
const getMondayOf = (d: Date) => { const r = new Date(d); r.setDate(d.getDate() - ((d.getDay() + 6) % 7)); return r; };

const WorkoutPage: React.FC = () => {
  const [weekStart, setWeekStart] = useState(getMondayOf(new Date()));
  const [selectedDate, setSelectedDate] = useState(fmt(new Date()));
  const [exercises, setExercises] = useState<Exercise[]>([]);
  const [plans, setPlans] = useState<WeeklyPlan[]>([]);
  const [log, setLog] = useState<WorkoutLog | null>(null);
  const [sets, setSets] = useState<ExerciseSet[]>([]);
  const [notes, setNotes] = useState('');
  const [saving, setSaving] = useState(false);
  const [weekLogs, setWeekLogs] = useState<Record<string, boolean>>({});

  useEffect(() => {
    exerciseApi.getAll().then(r => setExercises(r.data));
    weeklyPlanApi.getAll().then(r => setPlans(r.data));
  }, []);

  useEffect(() => {
    const end = addDays(weekStart, 6);
    workoutApi.getRange(fmt(weekStart), fmt(end)).then(r => {
      const map: Record<string, boolean> = {};
      r.data.forEach((w: WorkoutLog) => { if (w.sets?.length > 0) map[w.date] = true; });
      setWeekLogs(map);
    });
  }, [weekStart]);

  useEffect(() => {
    workoutApi.getByDate(selectedDate)
      .then(r => {
        if (r.status === 204 || !r.data) { setLog(null); setSets([]); setNotes(''); return; }
        setLog(r.data);
        setSets(r.data.sets || []);
        setNotes(r.data.notes || '');
      })
      .catch(() => { setLog(null); setSets([]); setNotes(''); });
  }, [selectedDate]);

  const addSet = () => {
    const newSet: ExerciseSet = { exerciseId: exercises[0]?.id || 0, setNumber: sets.length + 1, reps: 10, weight: undefined };
    setSets([...sets, newSet]);
  };

  const updateSet = (i: number, field: keyof ExerciseSet, val: any) => {
    const updated = [...sets];
    (updated[i] as any)[field] = val;
    setSets(updated);
  };

  const removeSet = (i: number) => {
    const updated = sets.filter((_, idx) => idx !== i).map((s, idx) => ({ ...s, setNumber: idx + 1 }));
    setSets(updated);
  };

  const save = async () => {
    setSaving(true);
    try {
      await workoutApi.save({ date: selectedDate, notes, sets });
      setWeekLogs(prev => ({ ...prev, [selectedDate]: sets.length > 0 }));
      alert('Workout saved! 💪');
    } catch { alert('Error saving workout.'); }
    finally { setSaving(false); }
  };

  const selectedDay = new Date(selectedDate + 'T12:00:00');
  const dayOfWeek = ((selectedDay.getDay() + 6) % 7) + 1;
  const planForDay = plans.find(p => p.dayOfWeek === dayOfWeek);

  const weekDays = Array.from({ length: 7 }, (_, i) => addDays(weekStart, i));
  const today = fmt(new Date());

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">Log Workout</h2>
        <div style={{ display: 'flex', gap: 8 }}>
          {sets.length > 0 && (
            <button className="btn btn-primary" onClick={save} disabled={saving}>
              {saving ? 'Saving...' : '💾 Save Workout'}
            </button>
          )}
        </div>
      </div>

      {/* Week navigator */}
      <div className="week-nav">
        <button className="week-btn" onClick={() => setWeekStart(addDays(weekStart, -7))}>‹</button>
        <span className="week-label">
          {weekStart.toLocaleDateString('en', { month: 'short', day: 'numeric' })} — {addDays(weekStart, 6).toLocaleDateString('en', { month: 'short', day: 'numeric', year: 'numeric' })}
        </span>
        <button className="week-btn" onClick={() => setWeekStart(addDays(weekStart, 7))}>›</button>
      </div>

      {/* Day selector */}
      <div className="days-grid" style={{ marginBottom: 24 }}>
        {weekDays.map((d, i) => {
          const ds = fmt(d);
          const hasLog = weekLogs[ds];
          const isSelected = ds === selectedDate;
          const isToday = ds === today;
          return (
            <div key={i} className={`day-card ${isSelected ? 'active' : ''} ${hasLog ? 'has-workout' : ''}`}
              onClick={() => setSelectedDate(ds)}>
              <div className="day-name" style={{ color: isToday ? 'var(--accent)' : '' }}>
                {d.toLocaleDateString('en', { weekday: 'short' })}
              </div>
              <div className="day-date">{d.getDate()}</div>
              <div className={`day-indicator ${hasLog ? 'logged' : 'empty'}`} />
            </div>
          );
        })}
      </div>

      {/* Workout area */}
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 20 }}>
          <div>
            <div className="card-title" style={{ marginBottom: 4 }}>
              {selectedDay.toLocaleDateString('en', { weekday: 'long', month: 'long', day: 'numeric' })}
            </div>
            {planForDay && (
              <span className="badge badge-muscle">📋 {planForDay.dayLabel}</span>
            )}
          </div>
          <button className="btn btn-secondary btn-sm" onClick={addSet}>+ Add Set</button>
        </div>

        {/* Notes */}
        <div className="form-group" style={{ marginBottom: 20 }}>
          <label>Workout Notes (optional)</label>
          <input value={notes} onChange={e => setNotes(e.target.value)} placeholder="e.g. Felt strong today, increased bench..." />
        </div>

        {/* Sets */}
        {sets.length === 0 ? (
          <div className="empty-state">
            No sets logged yet for this day.<br />
            <span style={{ color: 'var(--accent)', cursor: 'pointer', marginTop: 8, display: 'inline-block' }} onClick={addSet}>
              + Add your first set
            </span>
          </div>
        ) : (
          <>
            {/* Header row */}
            <div style={{ display: 'grid', gridTemplateColumns: '40px 1fr 80px 80px 100px auto', gap: 8, padding: '0 0 8px', borderBottom: '1px solid var(--border)', marginBottom: 4 }}>
              {['#', 'Exercise', 'Reps', 'Weight', 'Notes', ''].map((h, i) => (
                <div key={i} style={{ fontSize: 10, textTransform: 'uppercase', letterSpacing: 1.5, color: 'var(--text-muted)', fontWeight: 600 }}>{h}</div>
              ))}
            </div>

            {sets.map((s, i) => (
              <div key={i} className="set-row">
                <div className="set-num">{s.setNumber}</div>
                <select value={s.exerciseId} onChange={e => updateSet(i, 'exerciseId', Number(e.target.value))}>
                  {exercises.map(ex => <option key={ex.id} value={ex.id}>{ex.name} ({ex.muscleGroup})</option>)}
                </select>
                <input type="number" min="0" value={s.reps} onChange={e => updateSet(i, 'reps', Number(e.target.value))} placeholder="Reps" />
                <input type="number" min="0" step="0.5" value={s.weight ?? ''} onChange={e => updateSet(i, 'weight', e.target.value ? Number(e.target.value) : undefined)} placeholder="kg" />
                <input value={s.notes ?? ''} onChange={e => updateSet(i, 'notes', e.target.value)} placeholder="Notes" />
                <button className="btn btn-danger btn-sm" onClick={() => removeSet(i)}>✕</button>
              </div>
            ))}

            <div style={{ marginTop: 16, display: 'flex', gap: 10 }}>
              <button className="btn btn-secondary btn-sm" onClick={addSet}>+ Add Set</button>
              {sets.length > 0 && (
                <button className="btn btn-primary btn-sm" onClick={save} disabled={saving}>
                  {saving ? 'Saving...' : '💾 Save'}
                </button>
              )}
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default WorkoutPage;
