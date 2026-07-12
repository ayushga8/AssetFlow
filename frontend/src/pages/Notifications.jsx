import { useState, useEffect } from 'react';
import api from '../api';
import { format } from 'date-fns';

export default function Notifications() {
  const [notifs, setNotifs] = useState([]);
  const load = () => api.get('/notifications').then(r => setNotifs(r.data));
  useEffect(() => { load(); }, []);

  const markRead = async (id) => { await api.put(`/notifications/${id}/read`); load(); };
  const markAllRead = async () => { await api.put('/notifications/read-all'); load(); };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Notifications</h1>
        {notifs.some(n => !n.read) && <button className="btn secondary" onClick={markAllRead}>Mark All Read</button>}
      </div>
      <div className="card">
        {notifs.length === 0 ? <p className="empty">No notifications</p> :
          <div className="notif-list">
            {notifs.map(n => (
              <div key={n.id} className={`notif-item ${n.read ? '' : 'unread'}`} onClick={() => !n.read && markRead(n.id)}>
                <div className="notif-title">{n.title}</div>
                <div className="notif-msg">{n.message}</div>
                <div className="notif-time">{n.createdAt ? format(new Date(n.createdAt), 'MMM d, HH:mm') : ''}</div>
              </div>
            ))}
          </div>}
      </div>
    </div>
  );
}
