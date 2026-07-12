import { useState, useEffect } from 'react';
import api from '../api';
import { useAuth } from '../AuthContext';

const STATUS_FLOW = { PENDING: ['APPROVED', 'REJECTED'], APPROVED: ['ASSIGNED'], ASSIGNED: ['IN_PROGRESS'], IN_PROGRESS: ['RESOLVED'] };
const STATUS_COLOR = { PENDING: '#f59e0b', APPROVED: '#3b82f6', REJECTED: '#ef4444', ASSIGNED: '#8b5cf6', IN_PROGRESS: '#06b6d4', RESOLVED: '#10b981' };

export default function Maintenance() {
  const { user } = useAuth();
  const [requests, setRequests] = useState([]);
  const [assets, setAssets] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ assetId: '', description: '' });

  const isManager = ['ADMIN', 'ASSET_MANAGER'].includes(user?.role);
  const load = () => api.get('/maintenance-requests').then(r => setRequests(r.data));

  useEffect(() => {
    load();
    api.get('/assets').then(r => setAssets(r.data));
    api.get('/employees').then(r => setEmployees(r.data));
  }, []);

  const create = async (e) => {
    e.preventDefault();
    await api.post('/maintenance-requests', { assetId: Number(form.assetId), description: form.description });
    setShowForm(false);
    load();
  };

  const transition = async (id, status, extra = {}) => {
    try {
      await api.put(`/maintenance-requests/${id}/status`, { status, ...extra });
      load();
    } catch (err) { alert(err.response?.data?.error || 'Failed'); }
  };

  const handleAction = (req, newStatus) => {
    if (newStatus === 'ASSIGNED') {
      const techId = prompt('Enter technician employee ID:');
      if (techId) transition(req.id, newStatus, { technicianId: Number(techId) });
    } else if (newStatus === 'RESOLVED') {
      const notes = prompt('Resolution notes:');
      const condition = prompt('Post-maintenance condition (GOOD/FAIR/POOR):') || 'GOOD';
      transition(req.id, newStatus, { notes, condition });
    } else if (newStatus === 'REJECTED') {
      const notes = prompt('Rejection reason:');
      transition(req.id, newStatus, { notes });
    } else {
      transition(req.id, newStatus);
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Maintenance Management</h1>
        <button className="btn primary" onClick={() => setShowForm(!showForm)}>{showForm ? 'Cancel' : '+ Raise Request'}</button>
      </div>

      {showForm && (
        <div className="card form-card">
          <h3>New Maintenance Request</h3>
          <form onSubmit={create}>
            <div className="form-grid">
              <div><label>Asset *</label>
                <select value={form.assetId} onChange={e => setForm({ ...form, assetId: e.target.value })} required>
                  <option value="">Select asset...</option>
                  {assets.map(a => <option key={a.id} value={a.id}>{a.assetTag} — {a.name}</option>)}
                </select></div>
            </div>
            <div><label>Description *</label><textarea value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} required /></div>
            <button type="submit" className="btn primary">Submit</button>
          </form>
        </div>
      )}

      <div className="card">
        <table>
          <thead><tr><th>Asset</th><th>Reported By</th><th>Description</th><th>Status</th><th>Technician</th><th>Actions</th></tr></thead>
          <tbody>
            {requests.map(r => (
              <tr key={r.id}>
                <td className="mono">{r.asset?.assetTag}</td>
                <td>{r.reportedBy?.firstName} {r.reportedBy?.lastName}</td>
                <td>{r.description}</td>
                <td><span className="status-badge" style={{ background: STATUS_COLOR[r.status] }}>{r.status}</span></td>
                <td>{r.technician ? `${r.technician.firstName} ${r.technician.lastName}` : '—'}</td>
                <td>
                  {isManager && STATUS_FLOW[r.status]?.map(ns => (
                    <button key={ns} className={`btn small ${ns === 'REJECTED' ? 'danger' : ''}`} onClick={() => handleAction(r, ns)}>{ns}</button>
                  ))}
                </td>
              </tr>
            ))}
            {requests.length === 0 && <tr><td colSpan={6} className="empty">No maintenance requests</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
