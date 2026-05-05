import React, { useState, useEffect, useCallback } from 'react';
import { fetchEnrollments, fetchStudents, fetchCourses, enrollStudent, assignGrade, fetchStudentEnrollments } from '../services/api';
import { Plus, Award, Search, Loader2, ChevronLeft, ChevronRight, ArrowUpDown, X } from 'lucide-react';
import toast from 'react-hot-toast';

function Enrollments({ user }) {
  const [enrollments, setEnrollments] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [limit] = useState(8);
  const [search, setSearch] = useState('');
  const [sortBy, setSortBy] = useState('id');
  const [order, setOrder] = useState('asc');
  const [loading, setLoading] = useState(true);

  // For dropdowns in modals (Admin only)
  const [allStudents, setAllStudents] = useState([]);
  const [allCourses, setAllCourses] = useState([]);

  const [showEnrollModal, setShowEnrollModal] = useState(false);
  const [showGradeModal, setShowGradeModal] = useState(false);
  const [enrollData, setEnrollData] = useState({ studentId: '', courseId: '' });
  const [gradeData, setGradeData] = useState({ studentId: '', courseId: '', grade: '' });
  const [saving, setSaving] = useState(false);

  const isAdmin = user?.role === 'admin';

  const loadEnrollments = useCallback(async () => {
    setLoading(true);
    try {
      if (isAdmin) {
        const res = await fetchEnrollments({ page, limit, search, sortBy, order });
        setEnrollments(res.data || []);
        setTotal(res.total || 0);
      } else if (user?.id) {
        const res = await fetchStudentEnrollments(user.id);
        setEnrollments(res || []);
        setTotal(res ? res.length : 0);
      }
    } catch (err) {
      toast.error('Failed to load enrollments');
    } finally {
      setLoading(false);
    }
  }, [page, limit, search, sortBy, order, isAdmin, user?.id]);

  const loadDropdownData = async () => {
    try {
      const [sRes, cRes] = await Promise.all([
        isAdmin ? fetchStudents({ page: 1, limit: 1000 }) : Promise.resolve({ data: [] }),
        fetchCourses({ page: 1, limit: 1000 })
      ]);
      if (isAdmin) setAllStudents(sRes.data || []);
      setAllCourses(cRes.data || []);
    } catch (err) {
      console.error('Failed to load dropdown data', err);
    }
  };

  useEffect(() => { loadEnrollments(); }, [loadEnrollments]);
  useEffect(() => { loadDropdownData(); }, [isAdmin]);

  useEffect(() => {
    if (isAdmin) {
      const timer = setTimeout(() => { setPage(1); }, 300);
      return () => clearTimeout(timer);
    }
  }, [search, isAdmin]);

  const totalPages = isAdmin ? Math.ceil(total / limit) : 1;

  const handleSort = (col) => {
    if (!isAdmin) return;
    if (sortBy === col) {
      setOrder(order === 'asc' ? 'desc' : 'asc');
    } else {
      setSortBy(col);
      setOrder('asc');
    }
    setPage(1);
  };

  const handleEnroll = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await enrollStudent({
        studentId: parseInt(enrollData.studentId),
        courseId: parseInt(enrollData.courseId)
      });
      toast.success('Student enrolled successfully');
      setShowEnrollModal(false);
      setEnrollData({ studentId: '', courseId: '' });
      loadEnrollments();
    } catch (err) {
      toast.error('Enrollment failed');
    } finally {
      setSaving(false);
    }
  };

  const handleGrade = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await assignGrade({
        studentId: parseInt(gradeData.studentId),
        courseId: parseInt(gradeData.courseId),
        grade: parseFloat(gradeData.grade)
      });
      toast.success('Grade assigned successfully');
      setShowGradeModal(false);
      setGradeData({ studentId: '', courseId: '', grade: '' });
      loadEnrollments();
    } catch (err) {
      toast.error('Failed to assign grade');
    } finally {
      setSaving(false);
    }
  };

  const getGradeColor = (grade) => {
    if (grade === null || grade === undefined) return 'var(--text-secondary)';
    if (grade >= 90) return '#10b981';
    if (grade >= 75) return '#3b82f6';
    if (grade >= 60) return '#f59e0b';
    return '#ef4444';
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>{isAdmin ? 'Enrollments & Grading' : 'My Enrollments'}</h1>
          <p style={{ color: 'var(--text-secondary)' }}>
            {isAdmin ? `Manage student enrollments and assign grades • ${total} records` : `View your courses and grades • ${total} enrolled`}
          </p>
        </div>
        <div style={{display: 'flex', gap: '1rem'}}>
          {isAdmin && (
            <button className="btn btn-secondary" onClick={() => setShowGradeModal(true)}>
              <Award size={18} /> Assign Grade
            </button>
          )}
          <button className="btn btn-primary" onClick={() => {
            setEnrollData({ studentId: isAdmin ? '' : user.id, courseId: '' });
            setShowEnrollModal(true);
          }}>
            <Plus size={18} /> {isAdmin ? 'New Enrollment' : 'Enroll in Course'}
          </button>
        </div>
      </div>

      {/* Search (Admin Only) */}
      {isAdmin && (
        <div className="glass-card" style={{marginBottom: '1.5rem', padding: '1rem', display: 'flex', alignItems: 'center', gap: '0.75rem'}}>
          <Search size={18} style={{color: 'var(--text-secondary)'}} />
          <input 
            type="text" 
            placeholder="Search by student or course name..." 
            value={search} 
            onChange={e => setSearch(e.target.value)}
            style={{border: 'none', background: 'transparent', flex: 1, padding: '0.25rem', outline: 'none', color: 'var(--text-primary)'}} 
          />
          {search && (
            <button onClick={() => setSearch('')} style={{background:'none',border:'none',color:'var(--text-secondary)',cursor:'pointer'}}><X size={16}/></button>
          )}
        </div>
      )}

      {/* Table */}
      <div className="glass-card table-container">
        {loading ? (
          <div style={{display:'flex',justifyContent:'center',padding:'3rem'}}><Loader2 size={28} className="spin" style={{color:'var(--accent-primary)'}}/></div>
        ) : (
        <table>
          <thead>
            <tr>
              {isAdmin && (
                <th onClick={() => handleSort('id')} style={{cursor:'pointer',userSelect:'none'}}>
                  ID <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='id'?1:0.3}} />
                </th>
              )}
              {isAdmin && (
                <th onClick={() => handleSort('studentName')} style={{cursor:'pointer',userSelect:'none'}}>
                  Student <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='studentName'?1:0.3}} />
                </th>
              )}
              <th onClick={() => isAdmin ? handleSort('courseName') : null} style={{cursor:isAdmin?'pointer':'default',userSelect:'none'}}>
                Course {isAdmin && <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='courseName'?1:0.3}} />}
              </th>
              {!isAdmin && <th>Credits</th>}
              <th onClick={() => isAdmin ? handleSort('grade') : null} style={{cursor:isAdmin?'pointer':'default',userSelect:'none'}}>
                Grade {isAdmin && <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='grade'?1:0.3}} />}
              </th>
              {isAdmin && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {enrollments.length === 0 ? (
              <tr><td colSpan={isAdmin ? 5 : 3} style={{textAlign: 'center', padding: '2rem', color: 'var(--text-secondary)'}}>No enrollments found.</td></tr>
            ) : (
              enrollments.map(e => (
                <tr key={e.id}>
                  {isAdmin && <td><span className="badge primary">#{e.id}</span></td>}
                  {isAdmin && <td style={{fontWeight: 500}}>{e.studentName}</td>}
                  <td style={{fontWeight: !isAdmin ? 600 : 400}}>{e.courseName}</td>
                  {!isAdmin && <td>{e.credits}</td>}
                  <td>
                    {e.grade !== null && e.grade !== undefined ? (
                      <span style={{
                        fontWeight: 600,
                        color: getGradeColor(e.grade),
                        background: `${getGradeColor(e.grade)}15`,
                        padding: '0.25rem 0.75rem',
                        borderRadius: '9999px',
                        fontSize: '0.875rem',
                        border: `1px solid ${getGradeColor(e.grade)}30`
                      }}>
                        {e.grade.toFixed(1)}
                      </span>
                    ) : (
                      <span className="badge" style={{background: 'rgba(148,163,184,0.1)', color: 'var(--text-secondary)', border: '1px solid rgba(148,163,184,0.2)'}}>
                        Not Graded
                      </span>
                    )}
                  </td>
                  {isAdmin && (
                    <td>
                      <button className="btn btn-secondary btn-icon" title="Assign Grade" onClick={() => {
                        setGradeData({ studentId: e.studentId, courseId: e.courseId, grade: e.grade || '' });
                        setShowGradeModal(true);
                      }}>
                        <Award size={14} />
                      </button>
                    </td>
                  )}
                </tr>
              ))
            )}
          </tbody>
        </table>
        )}

        {/* Pagination (Admin Only) */}
        {isAdmin && totalPages > 1 && (
          <div style={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '1rem', borderTop: '1px solid var(--border-color)'}}>
            <span style={{color: 'var(--text-secondary)', fontSize: '0.875rem'}}>
              Showing {(page-1)*limit + 1}–{Math.min(page*limit, total)} of {total}
            </span>
            <div style={{display: 'flex', gap: '0.5rem'}}>
              <button className="btn btn-secondary btn-icon" disabled={page <= 1} onClick={() => setPage(p => p - 1)}>
                <ChevronLeft size={16} />
              </button>
              {Array.from({length: Math.min(totalPages, 5)}, (_, i) => {
                const p = i + 1;
                return (
                  <button key={p} className={`btn ${page === p ? 'btn-primary' : 'btn-secondary'} btn-icon`} onClick={() => setPage(p)} style={{minWidth: '36px'}}>
                    {p}
                  </button>
                );
              })}
              <button className="btn btn-secondary btn-icon" disabled={page >= totalPages} onClick={() => setPage(p => p + 1)}>
                <ChevronRight size={16} />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Enroll Modal */}
      {showEnrollModal && (
        <div className="modal-overlay">
          <div className="glass-card modal-content">
            <div className="modal-header">
              <h2>{isAdmin ? 'Enroll Student in Course' : 'Enroll in Course'}</h2>
              <button className="close-btn" onClick={() => setShowEnrollModal(false)}>✕</button>
            </div>
            <form onSubmit={handleEnroll}>
              {isAdmin && (
                <div className="form-group">
                  <label>Student</label>
                  <select required value={enrollData.studentId} onChange={e => setEnrollData({...enrollData, studentId: e.target.value})}>
                    <option value="">Select Student...</option>
                    {allStudents.map(s => <option key={s.id} value={s.id}>{s.name} (#{s.id})</option>)}
                  </select>
                </div>
              )}
              <div className="form-group">
                <label>Course</label>
                <select required value={enrollData.courseId} onChange={e => setEnrollData({...enrollData, courseId: e.target.value})}>
                  <option value="">Select Course...</option>
                  {allCourses.map(c => <option key={c.id} value={c.id}>{c.name} ({c.credits} Credits)</option>)}
                </select>
              </div>
              <div style={{display: 'flex', gap: '1rem', marginTop: '2rem'}}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowEnrollModal(false)} style={{flex: 1}}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving} style={{flex: 1, opacity: saving ? 0.7 : 1}}>
                  {saving ? <Loader2 size={16} className="spin" /> : 'Enroll'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Grade Modal (Admin Only) */}
      {isAdmin && showGradeModal && (
        <div className="modal-overlay">
          <div className="glass-card modal-content">
            <div className="modal-header">
              <h2>Assign Grade</h2>
              <button className="close-btn" onClick={() => setShowGradeModal(false)}>✕</button>
            </div>
            <form onSubmit={handleGrade}>
              <div className="form-group">
                <label>Student</label>
                <select required value={gradeData.studentId} onChange={e => setGradeData({...gradeData, studentId: e.target.value})}>
                  <option value="">Select Student...</option>
                  {allStudents.map(s => <option key={s.id} value={s.id}>{s.name} (#{s.id})</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Course</label>
                <select required value={gradeData.courseId} onChange={e => setGradeData({...gradeData, courseId: e.target.value})}>
                  <option value="">Select Course...</option>
                  {allCourses.map(c => <option key={c.id} value={c.id}>{c.name} (#{c.id})</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Grade (0–100)</label>
                <input required type="number" step="0.01" min="0" max="100" value={gradeData.grade} onChange={e => setGradeData({...gradeData, grade: e.target.value})} placeholder="85.50" />
              </div>
              <div style={{display: 'flex', gap: '1rem', marginTop: '2rem'}}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowGradeModal(false)} style={{flex: 1}}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving} style={{flex: 1, opacity: saving ? 0.7 : 1}}>
                  {saving ? <Loader2 size={16} className="spin" /> : 'Assign Grade'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default Enrollments;
