import { useState, useEffect } from 'react';
import api from '../api';
import { useAuth } from '../AuthContext';

export default function Assets() {
  const { user } = useAuth();
  const [assets, setAssets] = useState([]);
  const [categories, setCategories] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [filter, setFilter] = useState('');
  const [form, setForm] = useState({ name: '', description: '', categoryId: '', serialNumber: '', location: '', acquisitionDate: '', acquisitionCost: '', condition: 'NEW', bookable: false });
  const [error, setError] = useState('');

  const load = () => api.get('/assets').then(r => setAssets(r.data));
  useEffect(() => { load(); api.get('/asset-categories').then(r => setCategories(r.data)); }, []);

  const isManager = ['ADMIN', 'ASSET_MANAGER'].includes(user?.role);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/assets', { ...form, categoryId: Number(form.categoryId), acquisitionCost: form.acquisitionCost || null });
      setShowForm(false);
      setForm({ name: '', description: '', categoryId: '', serialNumber: '', location: '', acquisitionDate: '', acquisitionCost: '', condition: 'NEW', bookable: false });
      load();
    } catch (err) { setError(err.response?.data?.error || 'Failed'); }
  };

  const filtered = assets.filter(a =>
    !filter || a.name?.toLowerCase().includes(filter.toLowerCase()) ||
    a.assetTag?.toLowerCase().includes(filter.toLowerCase()) ||
    a.serialNumber?.toLowerCase().includes(filter.toLowerCase())
  );

  const statusColor = { AVAILABLE: '#10b981', ALLOCATED: '#3b82f6', UNDER_MAINTENANCE: '#f59e0b', LOST: '#ef4444', RETIRED: '#6b7280', DISPOSED: '#374151', RESERVED: '#8b5cf6' };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Asset Directory</h1>
        <div className="header-actions">
          <input className="search" placeholder="Search assets..." value={filter} onChange={e => setFilter(e.target.value)} />
          {isManager && <button className="btn primary" onClick={() => setShowForm(!showForm)}>{showForm ? 'Cancel' : '+ Register Asset'}</button>}
        </div>
      </div>

      {showForm && (
        <div className="card form-card">
          <h3>Register New Asset</h3>
          {error && <div className="alert error">{error}</div>}
          <form onSubmit={handleCreate}>
            <div className="form-grid">
              <div><label>Name *</label><input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} required /></div>
              <div><label>Category *</label>
                <select value={form.categoryId} onChange={e => setForm({ ...form, categoryId: e.target.value })} required>
                  <option value="">Select...</option>
                  {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select></div>
              <div><label>Serial Number</label><input value={form.serialNumber} onChange={e => setForm({ ...form, serialNumber: e.target.value })} /></div>
              <div><label>Location</label><input value={form.location} onChange={e => setForm({ ...form, location: e.target.value })} /></div>
              <div><label>Acquisition Date</label><input type="date" value={form.acquisitionDate} onChange={e => setForm({ ...form, acquisitionDate: e.target.value })} /></div>
              <div><label>Cost</label><input type="number" step="0.01" value={form.acquisitionCost} onChange={e => setForm({ ...form, acquisitionCost: e.target.value })} /></div>
              <div><label>Condition</label>
                <select value={form.condition} onChange={e => setForm({ ...form, condition: e.target.value })}>
                  {['NEW', 'GOOD', 'FAIR', 'POOR', 'DAMAGED'].map(c => <option key={c}>{c}</option>)}
                </select></div>
              <div className="checkbox-field"><label><input type="checkbox" checked={form.bookable} onChange={e => setForm({ ...form, bookable: e.target.checked })} /> Bookable (shared resource)</label></div>
            </div>
            <div><label>Description</label><textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} /></div>
            <button type="submit" className="btn primary">Register</button>
          </form>
        </div>
      )}

      <div className="card">
        <table>
          <thead><tr><th>Tag</th><th>Name</th><th>Category</th><th>Status</th><th>Condition</th><th>Location</th><th>Assignee</th></tr></thead>
          <tbody>
            {filtered.map(a => (
              <tr key={a.id}>
                <td className="mono">{a.assetTag}</td>
                <td>{a.name}</td>
                <td>{a.category?.name}</td>
                <td><span className="status-badge" style={{ background: statusColor[a.status] || '#6b7280' }}>{a.status}</span></td>
                <td>{a.condition}</td>
                <td>{a.location}</td>
                <td>{a.currentAssignee ? `${a.currentAssignee.firstName} ${a.currentAssignee.lastName}` : '—'}</td>
              </tr>
            ))}
            {filtered.length === 0 && <tr><td colSpan={7} className="empty">No assets found</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
