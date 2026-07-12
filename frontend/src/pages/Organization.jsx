import { useState, useEffect } from 'react';
import api from '../api';
import { useAuth } from '../AuthContext';

export default function Organization() {
  const { user } = useAuth();
  const [tab, setTab] = useState('departments');
  const [depts, setDepts] = useState([]);
  const [cats, setCats] = useState([]);
  const [emps, setEmps] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [deptForm, setDeptForm] = useState({ name: '', description: '' });
  const [catForm, setCatForm] = useState({ name: '', description: '' });

  const isAdmin = user?.role === 'ADMIN';
  const isManager = ['ADMIN', 'ASSET_MANAGER'].includes(user?.role);

  useEffect(() => {
    api.get('/departments').then(r => setDepts(r.data));
    api.get('/asset-categories').then(r => setCats(r.data));
    api.get('/employees').then(r => setEmps(r.data));
  }, []);

  const createDept = async (e) => {
    e.preventDefault();
    await api.post('/departments', deptForm);
    setShowForm(false);
    api.get('/departments').then(r => setDepts(r.data));
  };

  const createCat = async (e) => {
    e.preventDefault();
    await api.post('/asset-categories', catForm);
    setShowForm(false);
    api.get('/asset-categories').then(r => setCats(r.data));
  };

  const changeRole = async (empId) => {
    const role = prompt('New role (ADMIN, ASSET_MANAGER, DEPARTMENT_HEAD, EMPLOYEE):');
    if (role) {
      await api.put(`/employees/${empId}/role`, { role });
      api.get('/employees').then(r => setEmps(r.data));
    }
  };

  const toggleStatus = async (empId) => {
    await api.put(`/employees/${empId}/status`);
    api.get('/employees').then(r => setEmps(r.data));
  };

  const ROLE_COLOR = { ADMIN: '#ef4444', ASSET_MANAGER: '#8b5cf6', DEPARTMENT_HEAD: '#3b82f6', EMPLOYEE: '#6b7280' };

  return (
    <div className="page">
      <h1>Organization Setup</h1>

      <div className="tabs">
        <button className={tab === 'departments' ? 'tab active' : 'tab'} onClick={() => setTab('departments')}>Departments</button>
        <button className={tab === 'categories' ? 'tab active' : 'tab'} onClick={() => setTab('categories')}>Asset Categories</button>
        <button className={tab === 'employees' ? 'tab active' : 'tab'} onClick={() => setTab('employees')}>Employee Directory</button>
      </div>

      {tab === 'departments' && <>
        {isAdmin && <button className="btn primary mb" onClick={() => setShowForm(!showForm)}>+ Add Department</button>}
        {showForm && <div className="card form-card">
          <form onSubmit={createDept}>
            <div className="form-grid">
              <div><label>Name *</label><input value={deptForm.name} onChange={e => setDeptForm({ ...deptForm, name: e.target.value })} required /></div>
              <div><label>Description</label><input value={deptForm.description} onChange={e => setDeptForm({ ...deptForm, description: e.target.value })} /></div>
            </div>
            <button type="submit" className="btn primary">Create</button>
          </form>
        </div>}
        <div className="card">
          <table>
            <thead><tr><th>Name</th><th>Description</th><th>Head</th><th>Status</th></tr></thead>
            <tbody>
              {depts.map(d => <tr key={d.id}>
                <td>{d.name}</td><td>{d.description}</td>
                <td>{d.head ? `${d.head.firstName} ${d.head.lastName}` : '—'}</td>
                <td>{d.active ? '✅ Active' : '❌ Inactive'}</td>
              </tr>)}
            </tbody>
          </table>
        </div>
      </>}

      {tab === 'categories' && <>
        {isManager && <button className="btn primary mb" onClick={() => setShowForm(!showForm)}>+ Add Category</button>}
        {showForm && <div className="card form-card">
          <form onSubmit={createCat}>
            <div className="form-grid">
              <div><label>Name *</label><input value={catForm.name} onChange={e => setCatForm({ ...catForm, name: e.target.value })} required /></div>
              <div><label>Description</label><input value={catForm.description} onChange={e => setCatForm({ ...catForm, description: e.target.value })} /></div>
            </div>
            <button type="submit" className="btn primary">Create</button>
          </form>
        </div>}
        <div className="card">
          <table>
            <thead><tr><th>Name</th><th>Description</th></tr></thead>
            <tbody>{cats.map(c => <tr key={c.id}><td>{c.name}</td><td>{c.description}</td></tr>)}</tbody>
          </table>
        </div>
      </>}

      {tab === 'employees' && <div className="card">
        <table>
          <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Department</th><th>Status</th>{isAdmin && <th>Actions</th>}</tr></thead>
          <tbody>
            {emps.map(e => <tr key={e.id}>
              <td>{e.firstName} {e.lastName}</td><td>{e.email}</td>
              <td><span className="status-badge" style={{ background: ROLE_COLOR[e.role] }}>{e.role?.replace('_', ' ')}</span></td>
              <td>{e.department?.name || '—'}</td>
              <td>{e.active ? '✅' : '❌'}</td>
              {isAdmin && <td>
                <button className="btn small" onClick={() => changeRole(e.id)}>Change Role</button>
                <button className="btn small" onClick={() => toggleStatus(e.id)}>{e.active ? 'Deactivate' : 'Activate'}</button>
              </td>}
            </tr>)}
          </tbody>
        </table>
      </div>}
    </div>
  );
}
