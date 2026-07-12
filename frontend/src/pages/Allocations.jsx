import { useState, useEffect } from 'react';
import api from '../api';
import { useAuth } from '../AuthContext';

export default function Allocations() {
  const { user } = useAuth();
  const [allocations, setAllocations] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [assets, setAssets] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [showAlloc, setShowAlloc] = useState(false);
  const [form, setForm] = useState({ assetId: '', employeeId: '', expectedReturnDate: '', notes: '' });
  const [transferForm, setTransferForm] = useState({ assetId: '', toEmployeeId: '', reason: '' });
  const [showTransfer, setShowTransfer] = useState(false);
  const [error, setError] = useState('');
  const [tab, setTab] = useState('allocations');

  const isManager = ['ADMIN', 'ASSET_MANAGER', 'DEPARTMENT_HEAD'].includes(user?.role);

  const load = () => {
    api.get('/allocations').then(r => setAllocations(r.data));
    api.get('/transfer-requests').then(r => setTransfers(r.data));
  };

  useEffect(() => {
    load();
    api.get('/assets').then(r => setAssets(r.data));
    api.get('/employees').then(r => setEmployees(r.data));
  }, []);

  const allocate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/allocations', { assetId: Number(form.assetId), employeeId: Number(form.employeeId), expectedReturnDate: form.expectedReturnDate || null, notes: form.notes });
      setShowAlloc(false);
      load();
    } catch (err) { setError(err.response?.data?.error || 'Failed'); }
  };

  const returnAsset = async (id) => {
    try { await api.post(`/allocations/${id}/return`); load(); }
    catch (err) { alert(err.response?.data?.error || 'Failed'); }
  };

  const requestTransfer = async (e) => {
    e.preventDefault();
    try {
      await api.post('/transfer-requests', { assetId: Number(transferForm.assetId), toEmployeeId: Number(transferForm.toEmployeeId), reason: transferForm.reason });
      setShowTransfer(false);
      load();
    } catch (err) { setError(err.response?.data?.error || 'Failed'); }
  };

  const approveTransfer = async (id) => { await api.put(`/transfer-requests/${id}/approve`); load(); };
  const rejectTransfer = async (id) => { const reason = prompt('Rejection reason:'); if (reason) { await api.put(`/transfer-requests/${id}/reject`, { reason }); load(); } };

  const statusColor = { ACTIVE: '#3b82f6', RETURNED: '#10b981', OVERDUE: '#ef4444', TRANSFERRED: '#8b5cf6' };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Allocations & Transfers</h1>
        <div className="header-actions">
          {isManager && <button className="btn primary" onClick={() => { setShowAlloc(!showAlloc); setShowTransfer(false); }}>+ Allocate</button>}
          <button className="btn secondary" onClick={() => { setShowTransfer(!showTransfer); setShowAlloc(false); }}>Request Transfer</button>
        </div>
      </div>

      {error && <div className="alert error">{error}</div>}

      {showAlloc && (
        <div className="card form-card">
          <h3>Allocate Asset</h3>
          <form onSubmit={allocate}>
            <div className="form-grid">
              <div><label>Asset *</label>
                <select value={form.assetId} onChange={e => setForm({ ...form, assetId: e.target.value })} required>
                  <option value="">Select asset...</option>
                  {assets.filter(a => a.status === 'AVAILABLE').map(a => <option key={a.id} value={a.id}>{a.assetTag} — {a.name}</option>)}
                </select></div>
              <div><label>Employee *</label>
                <select value={form.employeeId} onChange={e => setForm({ ...form, employeeId: e.target.value })} required>
                  <option value="">Select employee...</option>
                  {employees.map(e => <option key={e.id} value={e.id}>{e.firstName} {e.lastName}</option>)}
                </select></div>
              <div><label>Expected Return Date</label><input type="date" value={form.expectedReturnDate} onChange={e => setForm({ ...form, expectedReturnDate: e.target.value })} /></div>
            </div>
            <button type="submit" className="btn primary">Allocate</button>
          </form>
        </div>
      )}

      {showTransfer && (
        <div className="card form-card">
          <h3>Request Transfer</h3>
          <form onSubmit={requestTransfer}>
            <div className="form-grid">
              <div><label>Asset (currently allocated) *</label>
                <select value={transferForm.assetId} onChange={e => setTransferForm({ ...transferForm, assetId: e.target.value })} required>
                  <option value="">Select...</option>
                  {assets.filter(a => a.status === 'ALLOCATED').map(a => <option key={a.id} value={a.id}>{a.assetTag} — {a.name} (→ {a.currentAssignee?.firstName})</option>)}
                </select></div>
              <div><label>Transfer To *</label>
                <select value={transferForm.toEmployeeId} onChange={e => setTransferForm({ ...transferForm, toEmployeeId: e.target.value })} required>
                  <option value="">Select...</option>
                  {employees.map(e => <option key={e.id} value={e.id}>{e.firstName} {e.lastName}</option>)}
                </select></div>
            </div>
            <div><label>Reason</label><textarea value={transferForm.reason} onChange={e => setTransferForm({ ...transferForm, reason: e.target.value })} /></div>
            <button type="submit" className="btn primary">Request</button>
          </form>
        </div>
      )}

      <div className="tabs">
        <button className={tab === 'allocations' ? 'tab active' : 'tab'} onClick={() => setTab('allocations')}>Allocations ({allocations.length})</button>
        <button className={tab === 'transfers' ? 'tab active' : 'tab'} onClick={() => setTab('transfers')}>Transfer Requests ({transfers.length})</button>
      </div>

      {tab === 'allocations' && (
        <div className="card">
          <table>
            <thead><tr><th>Asset</th><th>Employee</th><th>Date</th><th>Due</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {allocations.map(a => (
                <tr key={a.id}>
                  <td className="mono">{a.asset?.assetTag}</td>
                  <td>{a.employee?.firstName} {a.employee?.lastName}</td>
                  <td>{a.allocationDate}</td>
                  <td>{a.expectedReturnDate || '—'}</td>
                  <td><span className="status-badge" style={{ background: statusColor[a.status] }}>{a.status}</span></td>
                  <td>{(a.status === 'ACTIVE' || a.status === 'OVERDUE') && <button className="btn small" onClick={() => returnAsset(a.id)}>Return</button>}</td>
                </tr>
              ))}
              {allocations.length === 0 && <tr><td colSpan={6} className="empty">No allocations</td></tr>}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'transfers' && (
        <div className="card">
          <table>
            <thead><tr><th>Asset</th><th>From</th><th>To</th><th>Reason</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {transfers.map(t => (
                <tr key={t.id}>
                  <td className="mono">{t.asset?.assetTag}</td>
                  <td>{t.fromEmployee?.firstName} {t.fromEmployee?.lastName}</td>
                  <td>{t.toEmployee?.firstName} {t.toEmployee?.lastName}</td>
                  <td>{t.reason}</td>
                  <td><span className="status-badge">{t.status}</span></td>
                  <td>{t.status === 'PENDING' && isManager && <>
                    <button className="btn small success" onClick={() => approveTransfer(t.id)}>Approve</button>
                    <button className="btn small danger" onClick={() => rejectTransfer(t.id)}>Reject</button>
                  </>}</td>
                </tr>
              ))}
              {transfers.length === 0 && <tr><td colSpan={6} className="empty">No transfer requests</td></tr>}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
