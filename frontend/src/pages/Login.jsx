import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { GraduationCap, Loader2 } from 'lucide-react';
import { loginUser } from '../services/api';
import toast from 'react-hot-toast';

function Login({ onLogin }) {
  const navigate = useNavigate();
  const [role, setRole] = useState('admin');
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await loginUser({ role, identifier, password });
      if (data.success) {
        toast.success('Welcome back!');
        // Pass the token and user info to the parent
        onLogin({ 
          role: data.role, 
          token: data.token,
          name: data.role === 'admin' ? 'Administrator' : data.studentData?.name,
          id: data.studentData?.id || 0,
          ...data.studentData 
        });
        navigate('/');
      } else {
        setError(data.message);
      }
    } catch (err) {
      setError('Connection error. Is the backend running?');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{display: 'flex', height: '100vh', alignItems: 'center', justifyContent: 'center', background: 'var(--bg-primary)'}}>
      <div className="glass-card" style={{width: '100%', maxWidth: '420px', padding: '2.5rem'}}>
        <div style={{textAlign: 'center', marginBottom: '2rem'}}>
          <GraduationCap className="logo-icon" size={48} style={{margin: '0 auto 1rem'}} />
          <h2 style={{marginBottom: '0.25rem'}}>SCMS Portal</h2>
          <p style={{color: 'var(--text-secondary)', fontSize: '0.875rem'}}>Sign in to your account</p>
        </div>

        {error && (
          <div style={{padding: '0.75rem 1rem', background: 'rgba(239, 68, 68, 0.1)', color: 'var(--danger)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: '0.5rem', marginBottom: '1.25rem', fontSize: '0.875rem'}}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group" style={{display: 'flex', gap: '1rem', marginBottom: '1.5rem'}}>
            <label style={{display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', flex: 1, padding: '0.75rem', borderRadius: '0.5rem', border: role === 'admin' ? '2px solid var(--accent-primary)' : '1px solid var(--border-color)', background: role === 'admin' ? 'rgba(59,130,246,0.1)' : 'transparent', transition: 'all 0.2s'}}>
              <input type="radio" name="role" checked={role === 'admin'} onChange={() => setRole('admin')} style={{width: 'auto'}} /> Admin
            </label>
            <label style={{display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', flex: 1, padding: '0.75rem', borderRadius: '0.5rem', border: role === 'student' ? '2px solid var(--accent-primary)' : '1px solid var(--border-color)', background: role === 'student' ? 'rgba(59,130,246,0.1)' : 'transparent', transition: 'all 0.2s'}}>
              <input type="radio" name="role" checked={role === 'student'} onChange={() => setRole('student')} style={{width: 'auto'}} /> Student
            </label>
          </div>

          <div className="form-group">
            <label>{role === 'admin' ? 'Username' : 'Email Address'}</label>
            <input 
              type={role === 'student' ? 'email' : 'text'} 
              required 
              value={identifier} 
              onChange={e => setIdentifier(e.target.value)} 
              placeholder={role === 'admin' ? 'admin' : 'student@example.com'}
            />
          </div>

          <div className="form-group">
            <label>Password</label>
            <input 
              type="password" 
              required 
              value={password} 
              onChange={e => setPassword(e.target.value)} 
              placeholder="••••••••"
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading} style={{width: '100%', marginTop: '1rem', opacity: loading ? 0.7 : 1}}>
            {loading ? <><Loader2 size={18} className="spin" /> Signing In...</> : 'Sign In'}
          </button>
        </form>

        {role === 'student' && (
          <p style={{textAlign: 'center', marginTop: '1.5rem', color: 'var(--text-secondary)', fontSize: '0.875rem'}}>
            Don't have an account? <Link to="/signup" style={{color: 'var(--accent-primary)', textDecoration: 'none', fontWeight: 500}}>Sign up</Link>
          </p>
        )}
      </div>
    </div>
  );
}

export default Login;
