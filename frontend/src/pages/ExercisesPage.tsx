import React, { useEffect, useState } from 'react';
import { exerciseApi } from '../services/api';
import { Exercise, MUSCLE_GROUPS } from '../types';

const ExercisesPage: React.FC = () => {
  const [exercises, setExercises] = useState<Exercise[]>([]);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm] = useState({ name: '', muscleGroup: MUSCLE_GROUPS[0], description: '' });
  const [filter, setFilter] = useState('ALL');
  const [saving, setSaving] = useState(false);

  const load = () => exerciseApi.getAll().then(r => setExercises(r.data));
  useEffect(() => { load(); }, []);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault(); setSaving(true);
    try { await exerciseApi.create(form); setShowModal(false); setForm({ name: '', muscleGroup: MUSCLE_GROUPS[0], description: '' }); load(); }
    catch { alert('Error saving exercise.'); }
    finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this exercise?')) return;
    await exerciseApi.delete(id); load();
  };

  const filtered = filter === 'ALL' ? exercises : exercises.filter(e => e.muscleGroup === filter);
  const groups = ['ALL', ...MUSCLE_GROUPS];

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">Exercise Library</h2>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>+ Add Exercise</button>
      </div>

      {/* Filter tabs */}
      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 20 }}>
        {groups.map(g => (
          <button key={g} className={`btn btn-sm ${filter === g ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setFilter(g)}>
            {g}
          </button>
        ))}
      </div>

      <div className="card">
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Exercise Name</th><th>Muscle Group</th><th>Description</th><th></th></tr>
            </thead>
            <tbody>
              {filtered.length === 0 && (
                <tr><td colSpan={4} className="empty-state">
                  No exercises yet. Add your first one!
                </td></tr>
              )}
              {filtered.map(ex => (
                <tr key={ex.id}>
                  <td style={{ color: 'var(--text)', fontWeight: 600 }}>{ex.name}</td>
                  <td><span className="badge badge-muscle">{ex.muscleGroup}</span></td>
                  <td>{ex.description || '—'}</td>
                  <td><button className="btn btn-danger btn-sm" onClick={() => handleDelete(ex.id)}>✕</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {showModal && (
        <div className="overlay" onClick={e => e.target === e.currentTarget && setShowModal(false)}>
          <div className="modal">
            <div className="modal-header">
              <h3 className="modal-title">New Exercise</h3>
              <button className="close-btn" onClick={() => setShowModal(false)}>×</button>
            </div>
            <form onSubmit={handleSave}>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 14, marginBottom: 20 }}>
                <div className="form-group">
                  <label>Exercise Name</label>
                  <input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="e.g. Bench Press" required />
                </div>
                <div className="form-group">
                  <label>Muscle Group</label>
                  <select value={form.muscleGroup} onChange={e => setForm({ ...form, muscleGroup: e.target.value })}>
                    {MUSCLE_GROUPS.map(g => <option key={g} value={g}>{g}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Description (optional)</label>
                  <input value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="e.g. Barbell on flat bench" />
                </div>
              </div>
              <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving}>{saving ? 'Saving...' : 'Add Exercise'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ExercisesPage;
