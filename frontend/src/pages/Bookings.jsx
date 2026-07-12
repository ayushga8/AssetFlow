import { useState, useEffect } from 'react';
import api from '../api';

// ponytail: stub — basic table, no calendar widget
export default function Bookings() {
  const [bookings, setBookings] = useState([]);
  useEffect(() => { api.get('/bookings').then(r => setBookings(r.data)); }, []);

  return (
    <div className="page">
      <h1>Resource Bookings</h1>
      <div className="card">
        <table>
          <thead><tr><th>Asset</th><th>Booked By</th><th>Date</th><th>Time</th><th>Purpose</th><th>Status</th></tr></thead>
          <tbody>
            {bookings.map(b => (
              <tr key={b.id}>
                <td className="mono">{b.asset?.assetTag}</td>
                <td>{b.bookedBy?.firstName} {b.bookedBy?.lastName}</td>
                <td>{b.bookingDate}</td>
                <td>{b.startTime} – {b.endTime}</td>
                <td>{b.purpose}</td>
                <td><span className="status-badge">{b.status}</span></td>
              </tr>
            ))}
            {bookings.length === 0 && <tr><td colSpan={6} className="empty">No bookings yet</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
