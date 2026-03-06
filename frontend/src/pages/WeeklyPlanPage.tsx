import React, { useEffect, useState } from 'react';
import { weeklyPlanApi } from '../services/api';
import { WeeklyPlan, DAY_NAMES } from '../types';

const EXAMPLES = ['Chest & Triceps', 'Back & Biceps', 'Legs & Glutes', 'Shoulders & Arms', 'Push Day', 'Pull Day', 'Full Body', 'Cardio', 'Rest Day'];

const WeeklyPlanPage: React.FC = () => {
  const [plans, setPlans] = useState<WeeklyPlan[]>([]);
  const [editing, setEditing] = useState<number | null>(null);
  const [label, setLabel] = useState('');
  const [saving, setSaving] = useState(false);

  const load = () => weeklyPlanApi.getAll().then(r => setPlans(r.data));
  useEffect(() => { load(); }, []);

  const planMap = Object.fromEntries(plans.map(p => [p.dayOfWeek, p]));

  const handleSave = async (day: number) => {
    if (!label.trim()) return;
    setSaving(true);
    try {
      await weeklyPlanApi.save({ dayOfWeek: day, dayLabel: label });
      setEditing(null); setLabel(''); load();
    } finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    await weeklyPlanApi.delete(id); load();
  };

  const handleEdit = (day: number) => {
    setEditing(day);
    setLabel(planMap[day]?.dayLabel || '');
  };

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">Weekly Training Plan</h2>
      </div>

      <div className="card" style={{ marginBottom: 20, padding: 16, background: 'var(--accent-dim)', border: '1px solid rgba(240,165,0,0.2)' }}>
        <p style={{ fontSize: 13, color: 'var(--text-sub)' }}>
          💡 Set a focus for each day of the week. This will show as a guide when you log your workouts, and will appear in your Excel export.
        </p>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        {[1, 2, 3, 4, 5, 6, 7].map(day => {
          const plan = planMap[day];
          const isEditing = editing === day;
          return (
            <div key={day} className="card" style={{ display: 'flex', alignItems: 'center', gap: 16, padding: '16px 20px' }}>
              <div style={{ width: 100, flexShrink: 0 }}>
                <div style={{ fontFamily: 'Barlow Condensed', fontSize: 20, fontWeight: 800, color: 'var(--accent)', textTransform: 'uppercase' }}>
                  {DAY_NAMES[day].slice(0, 3)}
                </div>
                <div style={{ fontSize: 11, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: 1 }}>Day {day}</div>
              </div>

              {isEditing ? (
                <div style={{ flex: 1, display: 'flex', gap: 10, alignItems: 'center', flexWrap: 'wrap' }}>
                  <input
                    value={label} onChange={e => setLabel(e.target.value)}
                    placeholder="e.g. Chest & Triceps" style={{ flex: 1, minWidth: 200 }}
                    autoFocus
                  />
                  <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                    {EXAMPLES.map(ex => (
                      <button key={ex} className="btn btn-secondary btn-sm" onClick={() => setLabel(ex)} style={{ fontSize: 10 }}>{ex}</button>
                    ))}
                  </div>
                  <div style={{ display: 'flex', gap: 8 }}>
                    <button className="btn btn-primary btn-sm" onClick={() => handleSave(day)} disabled={saving}>Save</button>
                    <button className="btn btn-secondary btn-sm" onClick={() => { setEditing(null); setLabel(''); }}>Cancel</button>
                  </div>
                </div>
              ) : (
                <div style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                  <span style={{ fontSize: 16, fontWeight: 600, color: plan ? 'var(--text)' : 'var(--text-muted)' }}>
                    {plan ? plan.dayLabel : 'Not set — Rest Day'}
                  </span>
                  <div style={{ display: 'flex', gap: 8 }}>
                    <button className="btn btn-secondary btn-sm" onClick={() => handleEdit(day)}>
                      {plan ? 'Edit' : 'Set'}
                    </button>
                    {plan && (
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(plan.id)}>Remove</button>
                    )}
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default WeeklyPlanPage;
