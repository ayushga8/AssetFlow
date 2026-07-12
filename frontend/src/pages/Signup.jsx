import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import api from '../api';

export default function Signup() {
  const [step, setStep] = useState(1); // 1 = form, 2 = OTP
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '' });
  const [otp, setOtp] = useState('');
  const [maskedEmail, setMaskedEmail] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login: authLogin } = useAuth();
  const navigate = useNavigate();

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  // Step 1: Submit form → send OTP
  const handleSendOtp = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await api.post('/auth/signup/send-otp', form);
      setMaskedEmail(data.maskedEmail);
      setStep(2);
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to send OTP');
    } finally {
      setLoading(false);
    }
  };

  // Step 2: Verify OTP → account created
  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await api.post('/auth/signup/verify-otp', { email: form.email, otp });
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data.employee));
      window.location.href = '/';
    } catch (err) {
      setError(err.response?.data?.error || 'Verification failed');
    } finally {
      setLoading(false);
    }
  };

  const resendOtp = async () => {
    setError('');
    setLoading(true);
    try {
      await api.post('/auth/signup/send-otp', form);
      setError(''); // clear
      alert('OTP resent!');
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to resend');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-brand"><span className="brand-icon">◆</span> AssetFlow</div>

        {step === 1 && <>
          <h2>Create Account</h2>
          <p className="auth-subtitle">Join your organization's asset management platform.</p>
          {error && <div className="alert error">{error}</div>}
          <form onSubmit={handleSendOtp}>
            <div className="form-row">
              <div><label>First Name</label><input value={form.firstName} onChange={set('firstName')} required /></div>
              <div><label>Last Name</label><input value={form.lastName} onChange={set('lastName')} required /></div>
            </div>
            <label>Email</label>
            <input type="email" value={form.email} onChange={set('email')} required placeholder="you@company.com" />
            <label>Password</label>
            <input type="password" value={form.password} onChange={set('password')} required minLength={6} placeholder="Min 6 characters" />
            <button type="submit" className="btn primary full" disabled={loading}>
              {loading ? 'Sending OTP...' : 'Continue'}
            </button>
          </form>
        </>}

        {step === 2 && <>
          <h2>Verify Email</h2>
          <p className="auth-subtitle">We sent a 6-digit code to <strong>{maskedEmail}</strong></p>
          {error && <div className="alert error">{error}</div>}
          <form onSubmit={handleVerifyOtp}>
            <label>Verification Code</label>
            <input
              type="text"
              value={otp}
              onChange={e => setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))}
              required
              placeholder="000000"
              maxLength={6}
              className="otp-input"
              autoFocus
            />
            <button type="submit" className="btn primary full" disabled={loading || otp.length !== 6}>
              {loading ? 'Verifying...' : 'Verify & Create Account'}
            </button>
          </form>
          <div className="otp-actions">
            <button className="btn-link" onClick={resendOtp} disabled={loading}>Resend Code</button>
            <button className="btn-link" onClick={() => { setStep(1); setError(''); }}>← Back</button>
          </div>
        </>}

        <p className="auth-footer">Already have an account? <Link to="/login">Sign In</Link></p>
      </div>
    </div>
  );
}
