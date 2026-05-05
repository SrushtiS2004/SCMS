import client from '../api/client';

// ─── Auth (these don't need JWT token) ───────────────────────────
export const loginUser = async (credentials) => {
  const res = await fetch('http://localhost:8081/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials)
  });
  return res.json();
};

export const signupStudent = async (studentData) => {
  const res = await fetch('http://localhost:8081/api/auth/signup', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(studentData)
  });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
};

// ─── Students (JWT required) ─────────────────────────────────────
export const fetchStudents = async (params = {}) => {
  const { page = 1, limit = 10, search = '', sortBy = 'id', order = 'asc' } = params;
  const res = await client.get(`/students?page=${page}&limit=${limit}&search=${search}&sortBy=${sortBy}&order=${order}`);
  return res.data; // { data: [], total, page, limit }
};

export const fetchStudentById = async (id) => {
  const res = await client.get(`/students/${id}`);
  return res.data;
};

export const createStudent = async (student) => {
  const res = await client.post('/students', student);
  return res.data;
};

export const updateStudent = async (id, student) => {
  const res = await client.put(`/students/${id}`, student);
  return res.data;
};

export const deleteStudent = async (id) => {
  await client.delete(`/students/${id}`);
};

// ─── Courses (JWT required) ──────────────────────────────────────
export const fetchCourses = async (params = {}) => {
  const { page = 1, limit = 10, search = '', sortBy = 'id', order = 'asc' } = params;
  const res = await client.get(`/courses?page=${page}&limit=${limit}&search=${search}&sortBy=${sortBy}&order=${order}`);
  return res.data;
};

export const fetchCourseById = async (id) => {
  const res = await client.get(`/courses/${id}`);
  return res.data;
};

export const createCourse = async (course) => {
  const res = await client.post('/courses', course);
  return res.data;
};

export const updateCourse = async (id, course) => {
  const res = await client.put(`/courses/${id}`, course);
  return res.data;
};

export const deleteCourse = async (id) => {
  await client.delete(`/courses/${id}`);
};

// ─── Enrollments (JWT required) ──────────────────────────────────
export const fetchEnrollments = async (params = {}) => {
  const { page = 1, limit = 10, search = '', sortBy = 'id', order = 'asc' } = params;
  const res = await client.get(`/enrollments?page=${page}&limit=${limit}&search=${search}&sortBy=${sortBy}&order=${order}`);
  return res.data;
};

export const enrollStudent = async (enrollment) => {
  const res = await client.post('/enrollments', enrollment);
  return res.data;
};

export const assignGrade = async (gradeData) => {
  const res = await client.post('/enrollments/grade', gradeData);
  return res.data;
};

export const fetchStudentGPA = async (studentId) => {
  const res = await client.get(`/students/${studentId}/gpa`);
  return res.data;
};

export const fetchStudentEnrollments = async (studentId) => {
  const res = await client.get(`/students/${studentId}/enrollments`);
  return res.data;
};
