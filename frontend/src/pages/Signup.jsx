import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { GraduationCap, Loader2 } from 'lucide-react';
import { signupStudent } from '../services/api';
import toast from 'react-hot-toast';

function Signup() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({ name: '', email: '', dob: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await signupStudent(formData);
      toast.success('Account created! Please sign in.');
      navigate('/login');
    } catch (err) {
      setError(err.message || 'Error creating account');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{display: 'flex', height: '100vh', alignItems: 'center', justifyContent: 'center', background: 'var(--bg-primary)'}}>
      <div className="glass-card" style={{width: '100%', maxWidth: '450px', padding: '2.5rem'}}>
        <div style={{textAlign: 'center', marginBottom: '2rem'}}>
          <GraduationCap className="logo-icon" size={48} style={{margin: '0 auto 1rem'}} />
          <h2 style={{marginBottom: '0.25rem'}}>Student Registration</h2>
          <p style={{color: 'var(--text-secondary)', fontSize: '0.875rem'}}>Create your SCMS student account</p>
        </div>

        {error && (
          <div style={{padding: '0.75rem 1rem', background: 'rgba(239, 68, 68, 0.1)', color: 'var(--danger)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: '0.5rem', marginBottom: '1.25rem', fontSize: '0.875rem'}}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Full Name</label>
            <input required type="text" value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} placeholder="John Doe" />
          </div>
          <div className="form-group">
            <label>Email Address</label>
            <input required type="email" value={formData.email} onChange={e => setFormData({...formData, email: e.target.value})} placeholder="john@example.com" />
          </div>
          <div className="form-group">
            <label>Date of Birth</label>
            <input required type="date" value={formData.dob} onChange={e => setFormData({...formData, dob: e.target.value})} />
          </div>
          <div className="form-group">
            <label>Password</label>
            <input required type="password" value={formData.password} onChange={e => setFormData({...formData, password: e.target.value})} placeholder="••••••••" />
          </div>

          <button type="submit" className="btn btn-primary" disabled={loading} style={{width: '100%', marginTop: '1rem', opacity: loading ? 0.7 : 1}}>
            {loading ? <><Loader2 size={18} className="spin" /> Creating Account...</> : 'Create Account'}
          </button>
        </form>

        <p style={{textAlign: 'center', marginTop: '1.5rem', color: 'var(--text-secondary)', fontSize: '0.875rem'}}>
          Already have an account? <Link to="/login" style={{color: 'var(--accent-primary)', textDecoration: 'none', fontWeight: 500}}>Sign in</Link>
        </p>
      </div>
    </div>
  );
}

export default Signup;
