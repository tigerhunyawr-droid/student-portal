import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function CourseList({ onError }) {
  const [courses, setCourses] = useState([]);
  const [students, setStudents] = useState([]);
  const [query, setQuery] = useState('');
  const [form, setForm] = useState({ code: '', title: '', creditHours: 3, semester: 1, instructor: '' });
  const [enrolForm, setEnrolForm] = useState({ studentId: '', courseId: '', semester: 1 });
  const [message, setMessage] = useState('');

  const load = () => {
    api.listCourses(query).then((page) => setCourses(page.content)).catch((e) => onError(e.message));
    api.listStudents().then((page) => setStudents(page.content)).catch((e) => onError(e.message));
  };

  useEffect(() => { load(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const create = (e) => {
    e.preventDefault();
    api.createCourse({ ...form, creditHours: Number(form.creditHours), semester: Number(form.semester) })
      .then(() => { setForm({ code: '', title: '', creditHours: 3, semester: 1, instructor: '' }); load(); })
      .catch((err) => onError(err.message));
  };

  const enrol = (e) => {
    e.preventDefault();
    setMessage('');
    api.enrol(Number(enrolForm.studentId), Number(enrolForm.courseId), Number(enrolForm.semester))
      .then(() => setMessage('Enrolled successfully.'))
      .catch((err) => onError(err.message));
  };

  return (
    <section>
      <form className="form" onSubmit={create}>
        <input placeholder="Code (e.g. CP101)" value={form.code} required
          onChange={(e) => setForm({ ...form, code: e.target.value })} />
        <input placeholder="Title" value={form.title} required
          onChange={(e) => setForm({ ...form, title: e.target.value })} />
        <input type="number" min="1" max="6" placeholder="Credit hours" value={form.creditHours}
          onChange={(e) => setForm({ ...form, creditHours: e.target.value })} />
        <input type="number" min="1" max="12" placeholder="Semester" value={form.semester}
          onChange={(e) => setForm({ ...form, semester: e.target.value })} />
        <input placeholder="Instructor" value={form.instructor}
          onChange={(e) => setForm({ ...form, instructor: e.target.value })} />
        <button type="submit">Add course</button>
      </form>
      <div className="form">
        <input placeholder="Search code, title or instructor" value={query}
          onChange={(e) => setQuery(e.target.value)} />
        <button type="button" onClick={load}>Search</button>
      </div>
      <table>
        <thead>
          <tr><th>Code</th><th>Title</th><th>Credits</th><th>Semester</th><th>Instructor</th></tr>
        </thead>
        <tbody>
          {courses.map((course) => (
            <tr key={course.id}>
              <td>{course.code}</td>
              <td>{course.title}</td>
              <td>{course.creditHours}</td>
              <td>{course.semester}</td>
              <td>{course.instructor || '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <h2>Enrol a student</h2>
      <form className="form" onSubmit={enrol}>
        <select value={enrolForm.studentId} required
          onChange={(e) => setEnrolForm({ ...enrolForm, studentId: e.target.value })}>
          <option value="">Select student</option>
          {students.map((s) => <option key={s.id} value={s.id}>{s.fullName} ({s.registrationNumber})</option>)}
        </select>
        <select value={enrolForm.courseId} required
          onChange={(e) => setEnrolForm({ ...enrolForm, courseId: e.target.value })}>
          <option value="">Select course</option>
          {courses.map((c) => <option key={c.id} value={c.id}>{c.code} — {c.title}</option>)}
        </select>
        <input type="number" min="1" max="12" value={enrolForm.semester}
          onChange={(e) => setEnrolForm({ ...enrolForm, semester: e.target.value })} />
        <button type="submit">Enrol</button>
      </form>
      {message && <p>{message}</p>}
      <p>Enrolment rules: no duplicate enrolment, and at most 18 credit hours per semester.</p>
    </section>
  );
}
