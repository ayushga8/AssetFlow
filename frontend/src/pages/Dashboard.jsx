import { useState, useEffect } from 'react';
import api from '../api';
import { format } from 'date-fns';

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [overdue, setOverdue] = useState([]);
  const [upcoming, setUpcoming] = useState([]);
  const [activity, setActivity] = useState([]);

  useEffect(() => {
    api.get('/dashboard/stats').then(r => setStats(r.data));
    api.get('/dashboard/overdue').then(r => setOverdue(r.data));
    api.get('/dashboard/upcoming-returns').then(r => setUpcoming(r.data));
    api.get('/dashboard/recent-activity').then(r => setActivity(r.data));
  }, []);

  if (!stats) return <div className="loading">Loading dashboard...</div>;

  const cards = [
    { label: 'Total Assets', value: stats.totalAssets, color: 'var(--accent)' },
    { label: 'Available', value: stats.available, color: '#10b981' },
    { label: 'Allocated', value: stats.allocated, color: '#3b82f6' },
    { label: 'Under Maintenance', value: stats.underMaintenance, color: '#f59e0b' },
    { label: 'Overdue', value: stats.overdueAllocations, color: '#ef4444' },
    { label: 'Pending Maintenance', value: stats.pendingMaintenance, color: '#8b5cf6' },
  ];

  return (
    <div className="page">
      <h1>Dashboard</h1>
      <div className="kpi-grid">
        {cards.map(c => (
          <div key={c.label} className="kpi-card">
            <div className="kpi-value" style={{ color: c.color }}>{c.value}</div>
            <div className="kpi-label">{c.label}</div>
          </div>
        ))}
      </div>

      <div className="utilization-bar">
        <div className="util-label">Utilization</div>
        <div className="util-track">
          <div className="util-fill" style={{ width: `${stats.utilizationPercent}%` }}></div>
        </div>
        <div className="util-pct">{stats.utilizationPercent}%</div>
      </div>

      <div className="dashboard-grid">
        <div className="card">
          <h3>🔴 Overdue Allocations</h3>
          {overdue.length === 0 ? <p className="empty">No overdue items</p> :
            <table><thead><tr><th>Asset</th><th>Employee</th><th>Due Date</th></tr></thead>
              <tbody>{overdue.map(a => (
                <tr key={a.id}>
                  <td>{a.asset?.assetTag}</td>
                  <td>{a.employee?.firstName} {a.employee?.lastName}</td>
                  <td>{a.expectedReturnDate}</td>
                </tr>
              ))}</tbody></table>}
        </div>
        <div className="card">
          <h3>📅 Upcoming Returns (7 days)</h3>
          {upcoming.length === 0 ? <p className="empty">No upcoming returns</p> :
            <table><thead><tr><th>Asset</th><th>Employee</th><th>Due Date</th></tr></thead>
              <tbody>{upcoming.map(a => (
                <tr key={a.id}>
                  <td>{a.asset?.assetTag}</td>
                  <td>{a.employee?.firstName} {a.employee?.lastName}</td>
                  <td>{a.expectedReturnDate}</td>
                </tr>
              ))}</tbody></table>}
        </div>
      </div>

      <div className="card">
        <h3>📋 Recent Activity</h3>
        {activity.length === 0 ? <p className="empty">No activity yet</p> :
          <table><thead><tr><th>Action</th><th>Details</th><th>By</th><th>Time</th></tr></thead>
            <tbody>{activity.map(a => (
              <tr key={a.id}>
                <td><span className="status-badge">{a.action}</span></td>
                <td>{a.details}</td>
                <td>{a.performedBy?.firstName} {a.performedBy?.lastName}</td>
                <td>{a.createdAt ? format(new Date(a.createdAt), 'MMM d, HH:mm') : ''}</td>
              </tr>
            ))}</tbody></table>}
      </div>
    </div>
  );
}
