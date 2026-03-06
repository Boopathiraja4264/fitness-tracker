import React, { useEffect, useState } from 'react';
import { weightApi } from '../services/api';
import { WeightLog } from '../types';
import { Line } from 'react-chartjs-2';
import { Chart as ChartJS, CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Legend, Filler } from 'chart.js';

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Legend, Filler);

const WeightPage: React.FC = () => {
  const [weights, setWeights] = useState<WeightLog[]>([]);
  const [form, setForm] = useState({ date: new Date().toISOString().split('T')[0], weight: '', notes: '' });
  const [saving, setSaving] = useState(false);

  const load = () => weightApi.getAll().then(r => setWeights(r.data));
  useEffect(() => { load(); }, []);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault(); setSaving(true);
    try {
      await weightApi.save({ ...form, weight: parseFloat(form.weight) });
      setForm(f => ({ ...f, weight: '', notes: '' }));
      load();
    } catch { alert('Error saving weight.'); }
    finally { setSaving(false); }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Delete this entry?')) return;
    await weightApi.delete(id); load();
  };

  // Chart — last 30 entries reversed for chronological order
  const chartData = [...weights].reverse().slice(-30);
  const chartConfig = {
    labels: chartData.map(w => new Date(w.date + 'T12:00:00').toLocaleDateString('en', { month: 'short', day: 'numeric' })),
    datasets: [{
      label: 'Weight (kg)', data: chartData.map(w => w.weight),
      borderColor: '#f0a500', backgroundColor: 'rgba(240,165,0,0.08)',
      tension: 0.4, fill: true, pointBackgroundColor: '#f0a500', pointRadius: 4,
    }]
  };
  const chartOptions = {
    responsive: true,
    plugins: { legend: { display: false } },
    scales: {
      x: { ticks: { color: '#8b97a8' }, grid: { color: '#1e2836' } },
      y: { ticks: { color: '#8b97a8' }, grid: { color: '#1e2836' } }
    }
  };

  const startWeight = weights.length > 0 ? weights[weights.length - 1].weight : null;
  const currWeight = weights.length > 0 ? weights[0].weight : null;
  const totalChange = startWeight && currWeight ? currWeight - startWeight : null;
  const lowestWeight = weights.length > 0 ? Math.min(...weights.map(w => w.weight)) : null;

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">Weight Log</h2>
      </div>

      <div className="stats-row">
        <div className="stat blue">
          <div className="stat-label">Current Weight</div>
          <div className="stat-value blue">{currWeight ? `${currWeight} kg` : '—'}</div>
        </div>
        <div className="stat gold">
          <div className="stat-label">Starting Weight</div>
          <div className="stat-value gold">{startWeight ? `${startWeight} kg` : '—'}</div>
        </div>
        <div className="stat" style={{ borderBottom: `3px solid ${totalChange === null ? 'var(--border)' : totalChange < 0 ? 'var(--green)' : 'var(--red)'}` }}>
          <div className="stat-label">Total Change</div>
          <div className="stat-value" style={{ color: totalChange === null ? 'var(--text-muted)' : totalChange < 0 ? 'var(--green)' : 'var(--red)' }}>
            {totalChange !== null ? `${totalChange > 0 ? '+' : ''}${totalChange.toFixed(1)} kg` : '—'}
          </div>
        </div>
        <div className="stat green">
          <div className="stat-label">Lowest Recorded</div>
          <div className="stat-value green">{lowestWeight ? `${lowestWeight} kg` : '—'}</div>
        </div>
      </div>

      {/* Log form */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div className="card-title">Log Today's Weight</div>
        <form onSubmit={handleSave}>
          <div className="form-row">
            <div className="form-group">
              <label>Date</label>
              <input type="date" value={form.date} onChange={e => setForm({ ...form, date: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Weight (kg)</label>
              <input type="number" step="0.1" min="0" value={form.weight} onChange={e => setForm({ ...form, weight: e.target.value })} placeholder="e.g. 75.5" required />
            </div>
            <div className="form-group">
              <label>Notes (optional)</label>
              <input value={form.notes} onChange={e => setForm({ ...form, notes: e.target.value })} placeholder="e.g. Morning, fasted" />
            </div>
          </div>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving...' : '+ Log Weight'}
          </button>
        </form>
      </div>

      {/* Chart */}
      {chartData.length > 1 && (
        <div className="card" style={{ marginBottom: 20 }}>
          <div className="card-title">Weight Trend</div>
          <Line data={chartConfig} options={chartOptions} />
        </div>
      )}

      {/* History table */}
      <div className="card">
        <div className="card-title">History</div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Date</th><th>Day</th><th>Weight (kg)</th><th>Change</th><th>Notes</th><th></th></tr>
            </thead>
            <tbody>
              {weights.length === 0 && <tr><td colSpan={6} className="empty-state">No weight entries yet.</td></tr>}
              {weights.map((w, i) => {
                const prev = weights[i + 1];
                const change = prev ? w.weight - prev.weight : null;
                const d = new Date(w.date + 'T12:00:00');
                return (
                  <tr key={w.id}>
                    <td style={{ color: 'var(--text)', fontWeight: 600 }}>{d.toLocaleDateString()}</td>
                    <td>{d.toLocaleDateString('en', { weekday: 'long' })}</td>
                    <td style={{ fontWeight: 700, color: 'var(--accent)' }}>{w.weight} kg</td>
                    <td style={{ color: change === null ? '' : change < 0 ? 'var(--green)' : change > 0 ? 'var(--red)' : 'var(--text-sub)' }}>
                      {change !== null ? `${change > 0 ? '+' : ''}${change.toFixed(1)} kg` : '—'}
                    </td>
                    <td>{w.notes || '—'}</td>
                    <td><button className="btn btn-danger btn-sm" onClick={() => handleDelete(w.id!)}>✕</button></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default WeightPage;
