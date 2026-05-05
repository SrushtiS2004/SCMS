import React, { useState, useEffect, useCallback } from 'react';
import { fetchCourses, createCourse, updateCourse, deleteCourse } from '../services/api';
import { Plus, Search, Edit2, Trash2, Loader2, ChevronLeft, ChevronRight, ArrowUpDown, X } from 'lucide-react';
import toast from 'react-hot-toast';

function Courses({ user }) {
  const [courses, setCourses] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [limit] = useState(8);
  const [search, setSearch] = useState('');
  const [sortBy, setSortBy] = useState('id');
  const [order, setOrder] = useState('asc');
  const [loading, setLoading] = useState(true);

  const [showModal, setShowModal] = useState(false);
  const [editingCourse, setEditingCourse] = useState(null);
  const [formData, setFormData] = useState({ name: '', credits: '' });
  const [saving, setSaving] = useState(false);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(null);

  const isAdmin = user?.role === 'admin';

  const loadCourses = useCallback(async () => {
    setLoading(true);
    try {
      const res = await fetchCourses({ page, limit, search, sortBy, order });
      setCourses(res.data || []);
      setTotal(res.total || 0);
    } catch (err) {
      toast.error('Failed to load courses');
    } finally {
      setLoading(false);
    }
  }, [page, limit, search, sortBy, order]);

  useEffect(() => { loadCourses(); }, [loadCourses]);

  useEffect(() => {
    const timer = setTimeout(() => { setPage(1); }, 300);
    return () => clearTimeout(timer);
  }, [search]);

  const totalPages = Math.ceil(total / limit);

  const handleSort = (col) => {
    if (sortBy === col) {
      setOrder(order === 'asc' ? 'desc' : 'asc');
    } else {
      setSortBy(col);
      setOrder('asc');
    }
    setPage(1);
  };

  const openCreateModal = () => {
    setEditingCourse(null);
    setFormData({ name: '', credits: '' });
    setShowModal(true);
  };

  const openEditModal = (course) => {
    setEditingCourse(course);
    setFormData({ name: course.name, credits: String(course.credits) });
    setShowModal(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = { name: formData.name, credits: parseInt(formData.credits) };
      if (editingCourse) {
        await updateCourse(editingCourse.id, payload);
        toast.success('Course updated successfully');
      } else {
        await createCourse(payload);
        toast.success('Course created successfully');
      }
      setShowModal(false);
      loadCourses();
    } catch (err) {
      toast.error('Operation failed');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await deleteCourse(id);
      toast.success('Course deleted successfully');
      setShowDeleteConfirm(null);
      loadCourses();
    } catch (err) {
      toast.error('Failed to delete course');
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Course Catalog</h1>
          <p style={{ color: 'var(--text-secondary)' }}>
            {isAdmin ? `Manage available courses • ${total} records` : `Browse available courses • ${total} available`}
          </p>
        </div>
        {isAdmin && (
          <button className="btn btn-primary" onClick={openCreateModal}>
            <Plus size={18} /> Add Course
          </button>
        )}
      </div>

      {/* Search Bar */}
      <div className="glass-card" style={{marginBottom: '1.5rem', padding: '1rem', display: 'flex', alignItems: 'center', gap: '0.75rem'}}>
        <Search size={18} style={{color: 'var(--text-secondary)'}} />
        <input 
          type="text" 
          placeholder="Search courses..." 
          value={search} 
          onChange={e => setSearch(e.target.value)}
          style={{border: 'none', background: 'transparent', flex: 1, padding: '0.25rem', outline: 'none', color: 'var(--text-primary)'}} 
        />
        {search && (
          <button onClick={() => setSearch('')} style={{background:'none',border:'none',color:'var(--text-secondary)',cursor:'pointer'}}><X size={16}/></button>
        )}
      </div>

      {/* Table */}
      <div className="glass-card table-container">
        {loading ? (
          <div style={{display:'flex',justifyContent:'center',padding:'3rem'}}><Loader2 size={28} className="spin" style={{color:'var(--accent-primary)'}}/></div>
        ) : (
        <table>
          <thead>
            <tr>
              <th onClick={() => handleSort('id')} style={{cursor:'pointer',userSelect:'none'}}>
                ID <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='id'?1:0.3}} />
              </th>
              <th onClick={() => handleSort('name')} style={{cursor:'pointer',userSelect:'none'}}>
                Course Name <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='name'?1:0.3}} />
              </th>
              <th onClick={() => handleSort('credits')} style={{cursor:'pointer',userSelect:'none'}}>
                Credits <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='credits'?1:0.3}} />
              </th>
              {isAdmin && <th>Actions</th>}
            </tr>
          </thead>
          <tbody>
            {courses.length === 0 ? (
              <tr><td colSpan={isAdmin ? 4 : 3} style={{textAlign: 'center', padding: '2rem', color: 'var(--text-secondary)'}}>No courses found.</td></tr>
            ) : (
              courses.map(c => (
                <tr key={c.id}>
                  <td><span className="badge primary">#{c.id}</span></td>
                  <td style={{fontWeight: 500}}>{c.name}</td>
                  <td><span className="badge success">{c.credits} Credits</span></td>
                  {isAdmin && (
                    <td>
                      <div style={{display: 'flex', gap: '0.5rem'}}>
                        <button className="btn btn-secondary btn-icon" onClick={() => openEditModal(c)} title="Edit">
                          <Edit2 size={14} />
                        </button>
                        <button className="btn btn-danger btn-icon" onClick={() => setShowDeleteConfirm(c.id)} title="Delete">
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </td>
                  )}
                </tr>
              ))
            )}
          </tbody>
        </table>
        )}

        {/* Pagination */}
        {totalPages > 1 && (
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

      {/* Create/Edit Modal */}
      {showModal && (
        <div className="modal-overlay">
          <div className="glass-card modal-content">
            <div className="modal-header">
              <h2>{editingCourse ? 'Edit Course' : 'Add New Course'}</h2>
              <button className="close-btn" onClick={() => setShowModal(false)}>✕</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Course Name</label>
                <input required type="text" value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} placeholder="Data Structures" />
              </div>
              <div className="form-group">
                <label>Credits</label>
                <input required type="number" min="1" max="10" value={formData.credits} onChange={e => setFormData({...formData, credits: e.target.value})} placeholder="3" />
              </div>
              <div style={{display: 'flex', gap: '1rem', marginTop: '2rem'}}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)} style={{flex: 1}}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving} style={{flex: 1, opacity: saving ? 0.7 : 1}}>
                  {saving ? <Loader2 size={16} className="spin" /> : (editingCourse ? 'Update' : 'Add Course')}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation */}
      {showDeleteConfirm && (
        <div className="modal-overlay">
          <div className="glass-card modal-content" style={{maxWidth: '400px'}}>
            <div style={{textAlign: 'center', padding: '1rem'}}>
              <Trash2 size={40} style={{color: 'var(--danger)', marginBottom: '1rem'}} />
              <h2 style={{marginBottom: '0.5rem'}}>Delete Course?</h2>
              <p style={{color: 'var(--text-secondary)', marginBottom: '2rem'}}>
                This action cannot be undone. All associated enrollments will also be removed.
              </p>
              <div style={{display: 'flex', gap: '1rem'}}>
                <button className="btn btn-secondary" onClick={() => setShowDeleteConfirm(null)} style={{flex: 1}}>Cancel</button>
                <button className="btn btn-danger" onClick={() => handleDelete(showDeleteConfirm)} style={{flex: 1}}>Delete</button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default Courses;
