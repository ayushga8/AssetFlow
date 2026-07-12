import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from './AuthContext';
import { useState, useEffect } from 'react';
import api from './api';
import { HiOutlineViewGrid, HiOutlineCube, HiOutlineSwitchHorizontal,
  HiOutlineCog, HiOutlineOfficeBuilding, HiOutlineCalendar, HiOutlineBell, HiOutlineLogout } from 'react-icons/hi';

const NAV = [
  { to: '/', icon: HiOutlineViewGrid, label: 'Dashboard' },
  { to: '/assets', icon: HiOutlineCube, label: 'Assets' },
  { to: '/allocations', icon: HiOutlineSwitchHorizontal, label: 'Allocations' },
  { to: '/maintenance', icon: HiOutlineCog, label: 'Maintenance' },
  { to: '/organization', icon: HiOutlineOfficeBuilding, label: 'Organization', roles: ['ADMIN', 'ASSET_MANAGER', 'DEPARTMENT_HEAD'] },
  { to: '/bookings', icon: HiOutlineCalendar, label: 'Bookings' },
  { to: '/notifications', icon: HiOutlineBell, label: 'Notifications' },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    api.get('/notifications/unread-count').then(r => setUnread(r.data.count)).catch(() => {});
    const i = setInterval(() => {
      api.get('/notifications/unread-count').then(r => setUnread(r.data.count)).catch(() => {});
    }, 30000);
    return () => clearInterval(i);
  }, []);

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <span className="brand-icon">◆</span>
          <span className="brand-text">AssetFlow</span>
        </div>
        <nav className="sidebar-nav">
          {NAV.filter(n => !n.roles || n.roles.includes(user?.role)).map(n => (
            <NavLink key={n.to} to={n.to} end={n.to === '/'} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              <n.icon size={20} />
              <span>{n.label}</span>
              {n.label === 'Notifications' && unread > 0 && <span className="badge">{unread}</span>}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="user-info">
            <div className="user-avatar">{user?.firstName?.[0]}{user?.lastName?.[0]}</div>
            <div>
              <div className="user-name">{user?.firstName} {user?.lastName}</div>
              <div className="user-role">{user?.role?.replace('_', ' ')}</div>
            </div>
          </div>
          <button className="logout-btn" onClick={() => { logout(); navigate('/login'); }}>
            <HiOutlineLogout size={18} />
          </button>
        </div>
      </aside>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
