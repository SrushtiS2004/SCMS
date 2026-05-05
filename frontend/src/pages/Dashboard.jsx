import React, { useState, useEffect } from 'react';
import { Users, BookOpen, ClipboardList, TrendingUp, Loader2, GraduationCap, Award } from 'lucide-react';
import { fetchStudents, fetchCourses, fetchEnrollments, fetchStudentGPA, fetchStudentEnrollments } from '../services/api';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';

const CHART_COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899'];

function Dashboard({ user }) {
  const [adminStats, setAdminStats] = useState({ students: 0, courses: 0, enrollments: 0 });
  const [studentStats, setStudentStats] = useState({ gpa: 0, coursesCount: 0 });
  const [enrollmentData, setEnrollmentData] = useState([]);
  const [recentCourses, setRecentCourses] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user?.role === 'admin') {
      loadAdminStats();
    } else {
      loadStudentStats();
    }
  }, [user]);

  const loadAdminStats = async () => {
    try {
      const [studentsRes, coursesRes, enrollmentsRes] = await Promise.all([
        fetchStudents({ page: 1, limit: 1 }),
        fetchCourses({ page: 1, limit: 1 }),
        fetchEnrollments({ page: 1, limit: 100 })
      ]);

      setAdminStats({
        students: studentsRes.total,
        courses: coursesRes.total,
        enrollments: enrollmentsRes.total
      });

      const courseCount = {};
      (enrollmentsRes.data || []).forEach(e => {
        const name = e.courseName || 'Unknown';
        courseCount[name] = (courseCount[name] || 0) + 1;
      });
      setEnrollmentData(Object.entries(courseCount).map(([name, count]) => ({ name, count })));
    } catch (err) {
      console.error('Failed to load admin stats', err);
    } finally {
      setLoading(false);
    }
  };

  const loadStudentStats = async () => {
    try {
      if (!user?.id) return;
      const [gpaRes, enrollmentsRes] = await Promise.all([
        fetchStudentGPA(user.id),
        fetchStudentEnrollments(user.id)
      ]);
      
      setStudentStats({
        gpa: gpaRes,
        coursesCount: enrollmentsRes.length
      });
      setRecentCourses(enrollmentsRes.slice(0, 3)); // Show up to 3 recent courses
    } catch (err) {
      console.error('Failed to load student stats', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div style={{display: 'flex', alignItems: 'center', justifyContent: 'center', height: '50vh', color: 'var(--text-secondary)'}}>
        <Loader2 size={32} className="spin" />
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Dashboard Overview</h1>
          <p style={{ color: 'var(--text-secondary)' }}>
            {user?.role === 'admin' ? 'Welcome to the SCMS Admin Portal' : `Welcome back, ${user?.name}`}
          </p>
        </div>
      </div>

      {user?.role === 'admin' ? (
        <>
          {/* Admin Stats Cards */}
          <div className="grid-cards" style={{marginBottom: '2rem'}}>
            <div className="glass-card stat-card">
              <div className="stat-icon blue"><Users size={24} /></div>
              <div className="stat-info">
                <p>Total Students</p>
                <h3>{adminStats.students}</h3>
              </div>
            </div>
            <div className="glass-card stat-card">
              <div className="stat-icon purple"><BookOpen size={24} /></div>
              <div className="stat-info">
                <p>Total Courses</p>
                <h3>{adminStats.courses}</h3>
              </div>
            </div>
            <div className="glass-card stat-card">
              <div className="stat-icon green"><ClipboardList size={24} /></div>
              <div className="stat-info">
                <p>Total Enrollments</p>
                <h3>{adminStats.enrollments}</h3>
              </div>
            </div>
          </div>

          {/* Admin Charts */}
          {enrollmentData.length > 0 && (
            <div style={{display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem'}}>
              <div className="glass-card">
                <h2 style={{fontSize: '1.1rem', marginBottom: '1rem'}}>
                  <TrendingUp size={18} style={{verticalAlign: 'middle', marginRight: '0.5rem'}} />
                  Enrollments by Course
                </h2>
                <ResponsiveContainer width="100%" height={280}>
                  <BarChart data={enrollmentData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="rgba(0,0,0,0.05)" />
                    <XAxis dataKey="name" stroke="var(--text-secondary)" fontSize={12} tickLine={false} />
                    <YAxis stroke="var(--text-secondary)" fontSize={12} tickLine={false} allowDecimals={false} />
                    <Tooltip 
                      contentStyle={{background: 'var(--glass-bg)', border: '1px solid var(--border-color)', borderRadius: '8px', color: 'var(--text-primary)'}} 
                    />
                    <Bar dataKey="count" fill="var(--accent-primary)" radius={[6, 6, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>

              <div className="glass-card">
                <h2 style={{fontSize: '1.1rem', marginBottom: '1rem'}}>
                  📊 Course Distribution
                </h2>
                <ResponsiveContainer width="100%" height={280}>
                  <PieChart>
                    <Pie data={enrollmentData} dataKey="count" nameKey="name" cx="50%" cy="50%" outerRadius={100} label={({name, percent}) => `${name} (${(percent * 100).toFixed(0)}%)`} labelLine={false} fontSize={11}>
                      {enrollmentData.map((_, i) => (
                        <Cell key={i} fill={CHART_COLORS[i % CHART_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip contentStyle={{background: 'var(--glass-bg)', border: '1px solid var(--border-color)', borderRadius: '8px', color: 'var(--text-primary)'}} />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>
          )}
        </>
      ) : (
        <>
          {/* Student Stats Cards */}
          <div className="grid-cards" style={{marginBottom: '2rem'}}>
            <div className="glass-card stat-card">
              <div className="stat-icon purple"><GraduationCap size={24} /></div>
              <div className="stat-info">
                <p>Enrolled Courses</p>
                <h3>{studentStats.coursesCount}</h3>
              </div>
            </div>
            <div className="glass-card stat-card">
              <div className="stat-icon green"><Award size={24} /></div>
              <div className="stat-info">
                <p>Calculated GPA</p>
                <h3>{studentStats.gpa.toFixed(2)}</h3>
              </div>
            </div>
          </div>

          <div className="glass-card" style={{marginTop: '2rem'}}>
            <h2 style={{fontSize: '1.25rem', marginBottom: '1rem'}}>Recent Enrollments</h2>
            {recentCourses.length === 0 ? (
              <p style={{color: 'var(--text-secondary)'}}>You have not enrolled in any courses yet.</p>
            ) : (
              <div style={{display: 'flex', flexDirection: 'column', gap: '1rem'}}>
                {recentCourses.map((course) => (
                  <div key={course.id} style={{padding: '1rem', background: 'var(--bg-primary)', borderRadius: '0.5rem', border: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
                    <div>
                      <h4 style={{fontWeight: 600}}>{course.courseName}</h4>
                      <span style={{fontSize: '0.875rem', color: 'var(--text-secondary)'}}>{course.credits} Credits</span>
                    </div>
                    <div>
                      {course.grade != null ? (
                        <span className={`badge ${course.grade >= 60 ? 'success' : 'danger'}`}>
                          Grade: {course.grade}
                        </span>
                      ) : (
                        <span className="badge" style={{background: 'var(--bg-secondary)', border: '1px solid var(--border-color)'}}>
                          Not Graded
                        </span>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}

export default Dashboard;
