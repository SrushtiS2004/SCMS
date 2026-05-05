import React, { useState, useEffect } from 'react'
import { BrowserRouter, Routes, Route, Link, useLocation, Navigate } from 'react-router-dom'
import { GraduationCap, Users, BookOpen, ClipboardList, LayoutDashboard, LogOut, Sun, Moon } from 'lucide-react'
import { Toaster } from 'react-hot-toast'
import Dashboard from './pages/Dashboard'
import Students from './pages/Students'
import Courses from './pages/Courses'
import Enrollments from './pages/Enrollments'
import Login from './pages/Login'
import Signup from './pages/Signup'
import './App.css'

function Sidebar({ user, onLogout, theme, toggleTheme }) {
  const location = useLocation()
  
  const navItems = [
    { path: '/', label: 'Dashboard', icon: <LayoutDashboard size={20} /> },
    { path: '/courses', label: 'Courses', icon: <BookOpen size={20} /> },
    { path: '/enrollments', label: 'My Enrollments', icon: <ClipboardList size={20} /> }
  ]

  if (user?.role === 'admin') {
    navItems[2].label = 'Enrollments'; // Admins see all
    navItems.splice(1, 0, { path: '/students', label: 'Students', icon: <Users size={20} /> })
  }

  return (
    <div className="sidebar">
      <div className="logo" style={{display: 'flex', flexDirection: 'column', alignItems: 'flex-start'}}>
        <div style={{display: 'flex', alignItems: 'center', gap: '0.75rem', width: '100%', justifyContent: 'space-between'}}>
          <div style={{display: 'flex', alignItems: 'center', gap: '0.75rem'}}>
            <GraduationCap className="logo-icon" size={28} />
            <span>SCMS Portal</span>
          </div>
          <button onClick={toggleTheme} className="btn-icon" style={{background: 'transparent', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer'}}>
            {theme === 'dark' ? <Sun size={20} /> : <Moon size={20} />}
          </button>
        </div>
        <div style={{fontSize: '0.75rem', color: 'var(--text-secondary)', marginTop: '0.5rem', fontWeight: 500}}>
          {user?.role === 'admin' ? '🔐 Admin Mode' : `📚 Student: ${user?.name}`}
        </div>
      </div>
      
      <div className="nav-links" style={{flex: 1}}>
        {navItems.map(item => (
          <Link 
            key={item.path} 
            to={item.path} 
            className={`nav-item ${location.pathname === item.path ? 'active' : ''}`}
          >
            {item.icon}
            {item.label}
          </Link>
        ))}
      </div>

      <button onClick={onLogout} className="btn btn-secondary" style={{width: '100%', justifyContent: 'flex-start', color: 'var(--text-secondary)'}}>
        <LogOut size={18} /> Logout
      </button>
    </div>
  )
}

function App() {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user');
    return stored ? JSON.parse(stored) : null;
  });

  const [theme, setTheme] = useState(() => {
    return localStorage.getItem('theme') || 'dark';
  });

  useEffect(() => {
    if (theme === 'dark') {
      document.documentElement.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
    }
    localStorage.setItem('theme', theme);
  }, [theme]);

  const toggleTheme = () => setTheme(prev => prev === 'dark' ? 'light' : 'dark');

  // Listen for auth errors (401) from the API client
  useEffect(() => {
    const handler = () => {
      setUser(null);
    };
    window.addEventListener('auth-error', handler);
    return () => window.removeEventListener('auth-error', handler);
  }, []);

  const handleLogin = (userData) => {
    localStorage.setItem('user', JSON.stringify(userData));
    localStorage.setItem('token', userData.token);
    setUser(userData);
  };

  const handleLogout = () => {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    setUser(null);
  };

  return (
    <BrowserRouter>
      <Toaster 
        position="top-right" 
        toastOptions={{
          style: {
            background: 'var(--glass-bg)',
            color: 'var(--text-primary)',
            border: '1px solid var(--border-color)',
            backdropFilter: 'blur(12px)',
          },
          success: { iconTheme: { primary: 'var(--success)', secondary: 'var(--bg-primary)' } },
          error: { iconTheme: { primary: 'var(--danger)', secondary: 'var(--bg-primary)' } },
        }}
      />
      {!user ? (
        <Routes>
          <Route path="/login" element={<Login onLogin={handleLogin} />} />
          <Route path="/signup" element={<Signup />} />
          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      ) : (
        <div className="app-container">
          <Sidebar user={user} onLogout={handleLogout} theme={theme} toggleTheme={toggleTheme} />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<Dashboard user={user} />} />
              <Route path="/courses" element={<Courses user={user} />} />
              <Route path="/enrollments" element={<Enrollments user={user} />} />
              {user.role === 'admin' && (
                <>
                  <Route path="/students" element={<Students />} />
                </>
              )}
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      )}
    </BrowserRouter>
  )
}

export default App
