import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function AttendanceList({ onError }) {
  const [students, setStudents] = useState([]);
  const [enrolments, setEnrolments] = useState([]);
  const [selectedStudent, setSelectedStudent] = useState('');
  const [form, setForm] = useState({ enrolmentId: '', sessionDate: new Date().toISOString().slice(0, 10), status: 'PRESENT' });
  const [summary, setSummary] = useState(null);
  const [gradeForm, setGradeForm] = useState({ enrolmentId: '', marks: '' });
  const [message, setMessage] = useState('');

  useEffect(() => {
    api.listStudents().then((page) => setStudents(page.content)).catch((e) => onError(e.message));
  }, [onError]);

  const loadEnrolments = (studentId) => {
    setSelectedStudent(studentId);
    api.enrolmentsForStudent(studentId)
      .then(setEnrolments)
      .catch((e) => onError(e.message));
  };

  const mark = (e) => {
    e.preventDefault();
    api.markAttendance(Number(form.enrolmentId), form.sessionDate, form.status)
      .then(() => api.attendanceSummary(Number(form.enrolmentId)))
      .then(setSummary)
      .catch((err) => onError(err.message));
  };

  const grade = (e) => {
    e.preventDefault();
    setMessage('');
    api.recordGrade(Number(gradeForm.enrolmentId), Number(gradeForm.marks))
      .then((updated) => {
        setMessage(`Graded ${updated.courseCode}: ${updated.marks} marks = ${updated.letterGrade}.`);
        loadEnrolments(selectedStudent);
      })
      .catch((err) => onError(err.message));
  };

  return (
    <section>
      <div className="form">
        <select value={selectedStudent} onChange={(e) => loadEnrolments(e.target.value)}>
          <option value="">Select student</option>
          {students.map((s) => <option key={s.id} value={s.id}>{s.fullName} ({s.registrationNumber})</option>)}
        </select>
      </div>
      {enrolments.length > 0 && (
        <table>
          <thead><tr><th>Course</th><th>Semester</th><th>Status</th><th>Marks</th><th>Grade</th></tr></thead>
          <tbody>
            {enrolments.map((e) => (
              <tr key={e.id}>
                <td>{e.courseCode} — {e.courseTitle}</td>
                <td>{e.semester}</td>
                <td>{e.status}</td>
                <td>{e.marks ?? '—'}</td>
                <td>{e.letterGrade ?? '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <h2>Mark attendance</h2>
      <form className="form" onSubmit={mark}>
        <select value={form.enrolmentId} required
          onChange={(e) => setForm({ ...form, enrolmentId: e.target.value })}>
          <option value="">Select enrolment</option>
          {enrolments.map((e) => <option key={e.id} value={e.id}>{e.courseCode}</option>)}
        </select>
        <input type="date" value={form.sessionDate} required
          onChange={(e) => setForm({ ...form, sessionDate: e.target.value })} />
        <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
          <option value="PRESENT">Present</option>
          <option value="ABSENT">Absent</option>
          <option value="LEAVE">Leave</option>
        </select>
        <button type="submit">Mark</button>
      </form>
      {summary && (
        <p>
          {summary.studentName} — {summary.courseCode}: {summary.attendancePercentage}% attendance
          ({summary.present} present / {summary.totalSessions} sessions)
          {summary.lowAttendance ? ' — below 75%, flagged.' : ''}
        </p>
      )}
      <h2>Record a grade</h2>
      <form className="form" onSubmit={grade}>
        <select value={gradeForm.enrolmentId} required
          onChange={(e) => setGradeForm({ ...gradeForm, enrolmentId: e.target.value })}>
          <option value="">Select enrolment</option>
          {enrolments.map((e) => <option key={e.id} value={e.id}>{e.courseCode}</option>)}
        </select>
        <input type="number" min="0" max="100" step="0.5" placeholder="Marks out of 100" value={gradeForm.marks} required
          onChange={(e) => setGradeForm({ ...gradeForm, marks: e.target.value })} />
        <button type="submit">Save grade</button>
      </form>
      {message && <p>{message}</p>}
      <p>The letter grade is derived from the marks (85+ A, 80+ A-, 75+ B+, 70+ B, 65+ B-, 60+ C+, 50+ C, below 50 F).</p>
    </section>
  );
}
