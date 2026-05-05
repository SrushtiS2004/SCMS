import React, { useState, useEffect, useCallback } from 'react';
import { fetchStudents, createStudent, updateStudent, deleteStudent } from '../services/api';
import { Plus, Search, Edit2, Trash2, Loader2, ChevronLeft, ChevronRight, ArrowUpDown, X } from 'lucide-react';
import toast from 'react-hot-toast';

function Students() {
  const [students, setStudents] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [limit] = useState(8);
  const [search, setSearch] = useState('');
  const [sortBy, setSortBy] = useState('id');
  const [order, setOrder] = useState('asc');
  const [loading, setLoading] = useState(true);
  
  const [showModal, setShowModal] = useState(false);
  const [editingStudent, setEditingStudent] = useState(null);
  const [formData, setFormData] = useState({ name: '', email: '', dob: '' });
  const [saving, setSaving] = useState(false);

  const [showDeleteConfirm, setShowDeleteConfirm] = useState(null);

  const loadStudents = useCallback(async () => {
    setLoading(true);
    try {
      const res = await fetchStudents({ page, limit, search, sortBy, order });
      setStudents(res.data || []);
      setTotal(res.total || 0);
    } catch (err) {
      toast.error('Failed to load students');
    } finally {
      setLoading(false);
    }
  }, [page, limit, search, sortBy, order]);

  useEffect(() => { loadStudents(); }, [loadStudents]);

  // Debounce search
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
    setEditingStudent(null);
    setFormData({ name: '', email: '', dob: '' });
    setShowModal(true);
  };

  const openEditModal = (student) => {
    setEditingStudent(student);
    setFormData({ name: student.name, email: student.email, dob: student.dob || '' });
    setShowModal(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (editingStudent) {
        await updateStudent(editingStudent.id, formData);
        toast.success('Student updated successfully');
      } else {
        await createStudent(formData);
        toast.success('Student registered successfully');
      }
      setShowModal(false);
      loadStudents();
    } catch (err) {
      toast.error('Operation failed');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await deleteStudent(id);
      toast.success('Student deleted successfully');
      setShowDeleteConfirm(null);
      loadStudents();
    } catch (err) {
      toast.error('Failed to delete student');
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Students Directory</h1>
          <p style={{ color: 'var(--text-secondary)' }}>Manage student registrations • {total} records</p>
        </div>
        <button className="btn btn-primary" onClick={openCreateModal}>
          <Plus size={18} /> Register Student
        </button>
      </div>

      {/* Search Bar */}
      <div className="glass-card" style={{marginBottom: '1.5rem', padding: '1rem', display: 'flex', alignItems: 'center', gap: '0.75rem'}}>
        <Search size={18} style={{color: 'var(--text-secondary)'}} />
        <input 
          type="text" 
          placeholder="Search by name or email..." 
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
                Name <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='name'?1:0.3}} />
              </th>
              <th onClick={() => handleSort('email')} style={{cursor:'pointer',userSelect:'none'}}>
                Email <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='email'?1:0.3}} />
              </th>
              <th onClick={() => handleSort('dob')} style={{cursor:'pointer',userSelect:'none'}}>
                Date of Birth <ArrowUpDown size={12} style={{verticalAlign:'middle',opacity:sortBy==='dob'?1:0.3}} />
              </th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {students.length === 0 ? (
              <tr><td colSpan="5" style={{textAlign: 'center', padding: '2rem', color: 'var(--text-secondary)'}}>No students found.</td></tr>
            ) : (
              students.map(s => (
                <tr key={s.id}>
                  <td><span className="badge primary">#{s.id}</span></td>
                  <td style={{fontWeight: 500}}>{s.name}</td>
                  <td style={{color: 'var(--text-secondary)'}}>{s.email}</td>
                  <td>{s.dob}</td>
                  <td>
                    <div style={{display: 'flex', gap: '0.5rem'}}>
                      <button className="btn btn-secondary btn-icon" onClick={() => openEditModal(s)} title="Edit">
                        <Edit2 size={14} />
                      </button>
                      <button className="btn btn-danger btn-icon" onClick={() => setShowDeleteConfirm(s.id)} title="Delete">
                        <Trash2 size={14} />
                      </button>
                    </div>
                  </td>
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
              <h2>{editingStudent ? 'Edit Student' : 'Register New Student'}</h2>
              <button className="close-btn" onClick={() => setShowModal(false)}>✕</button>
            </div>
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
              <div style={{display: 'flex', gap: '1rem', marginTop: '2rem'}}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)} style={{flex: 1}}>Cancel</button>
                <button type="submit" className="btn btn-primary" disabled={saving} style={{flex: 1, opacity: saving ? 0.7 : 1}}>
                  {saving ? <Loader2 size={16} className="spin" /> : (editingStudent ? 'Update' : 'Register')}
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
              <h2 style={{marginBottom: '0.5rem'}}>Delete Student?</h2>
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

export default Students;
