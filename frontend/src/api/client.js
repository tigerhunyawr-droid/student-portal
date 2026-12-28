// Minimal API client for the Student Portal backend.
// The dev API key is the same default as the backend (change it in production).
const API_KEY = import.meta.env.VITE_API_KEY || 'portal-local-2026';
const BASE = import.meta.env.VITE_API_BASE || '';

async function request(path, options = {}) {
  const response = await fetch(BASE + path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'X-API-Key': API_KEY,
      ...(options.headers || {})
    }
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.detail || `Request failed with ${response.status}`);
  }
  if (response.status === 204) return null;
  return response.json();
}

export const api = {
  stats: () => request('/api/v1/admin/stats'),
  lowAttendance: () => request('/api/v1/admin/low-attendance'),
  listStudents: (q = '') => request(`/api/v1/students?size=50${q ? `&q=${encodeURIComponent(q)}` : ''}`),
  createStudent: (student) => request('/api/v1/students', { method: 'POST', body: JSON.stringify(student) }),
  deleteStudent: (id) => request(`/api/v1/students/${id}`, { method: 'DELETE' }),
  listCourses: (q = '') => request(`/api/v1/courses?size=50${q ? `&q=${encodeURIComponent(q)}` : ''}`),
  createCourse: (course) => request('/api/v1/courses', { method: 'POST', body: JSON.stringify(course) }),
  enrolmentsForStudent: (studentId) => request(`/api/v1/enrolments?studentId=${studentId}`),
  enrol: (studentId, courseId, semester) =>
    request('/api/v1/enrolments', { method: 'POST', body: JSON.stringify({ studentId, courseId, semester }) }),
  recordGrade: (enrolmentId, marks) =>
    request(`/api/v1/enrolments/${enrolmentId}/grade`, { method: 'POST', body: JSON.stringify({ marks }) }),
  academicRecord: (studentId) => request(`/api/v1/enrolments/students/${studentId}/academic-record`),
  markAttendance: (enrolmentId, sessionDate, status) =>
    request('/api/v1/attendance', { method: 'POST', body: JSON.stringify({ enrolmentId, sessionDate, status }) }),
  attendanceSummary: (enrolmentId) => request(`/api/v1/attendance/enrolments/${enrolmentId}/summary`),
  timetable: (semester) => request(`/api/v1/timetable?semester=${semester}`),
  addSlot: (slot) => request('/api/v1/timetable', { method: 'POST', body: JSON.stringify(slot) }),
  listNotices: () => request('/api/v1/notices'),
  createNotice: (notice) => request('/api/v1/notices', { method: 'POST', body: JSON.stringify(notice) }),
  deleteNotice: (id) => request(`/api/v1/notices/${id}`, { method: 'DELETE' })
};
