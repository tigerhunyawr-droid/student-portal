import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function StudentList({ onError }) {
  const [students, setStudents] = useState([]);
  const [query, setQuery] = useState('');
  const [form, setForm] = useState({ registrationNumber: '', fullName: '', programme: 'BS Software Engineering', semester: 1, email: '' });
  const [record, setRecord] = useState(null);

  const load = () => api.listStudents(query).then((page) => setStudents(page.content)).catch((e) => onError(e.message));

  useEffect(() => { load(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const create = (e) => {
    e.preventDefault();
    api.createStudent({ ...form, semester: Number(form.semester) })
      .then(() => { setForm({ registrationNumber: '', fullName: '', programme: 'BS Software Engineering', semester: 1, email: '' }); load(); })
      .catch((err) => onError(err.message));
  };

  const showRecord = (student) => {
    api.academicRecord(student.id)
      .then(setRecord)
      .catch((err) => onError(err.message));
  };

  return (
    <section>
      <form className="form" onSubmit={create}>
        <input placeholder="Registration no. (e.g. L1F26BSSE0030)" value={form.registrationNumber} required
          onChange={(e) => setForm({ ...form, registrationNumber: e.target.value })} />
        <input placeholder="Full name" value={form.fullName} required
          onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
        <input placeholder="Programme" value={form.programme} required
          onChange={(e) => setForm({ ...form, programme: e.target.value })} />
        <input type="number" min="1" max="12" placeholder="Semester" value={form.semester}
          onChange={(e) => setForm({ ...form, semester: e.target.value })} />
        <input placeholder="Email (optional)" value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <button type="submit">Add student</button>
      </form>
      <div className="form">
        <input placeholder="Search name, reg. no. or programme" value={query}
          onChange={(e) => setQuery(e.target.value)} />
        <button type="button" onClick={load}>Search</button>
      </div>
      <table>
        <thead>
          <tr><th>Reg. no.</th><th>Name</th><th>Programme</th><th>Semester</th><th>Status</th><th></th></tr>
        </thead>
        <tbody>
          {students.map((student) => (
            <tr key={student.id}>
              <td>{student.registrationNumber}</td>
              <td>{student.fullName}</td>
              <td>{student.programme}</td>
              <td>{student.semester}</td>
              <td>{student.status}</td>
              <td>
                <button type="button" onClick={() => showRecord(student)}>CGPA</button>{' '}
                <button type="button" onClick={() => api.deleteStudent(student.id).then(load).catch((err) => onError(err.message))}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {record && (
        <section>
          <h2>Academic record — {record.studentName} ({record.registrationNumber})</h2>
          <p><strong>CGPA: {record.cgpa}</strong> — {record.standing}</p>
          <ul>
            {record.semesters.map((s) => (
              <li key={s.semester}>Semester {s.semester}: GPA {s.gpa} ({s.creditHours} credit hours)</li>
            ))}
          </ul>
          <table>
            <thead><tr><th>Course</th><th>Marks</th><th>Grade</th><th>Points</th></tr></thead>
            <tbody>
              {record.enrolments.map((e) => (
                <tr key={e.id}>
                  <td>{e.courseCode} — {e.courseTitle}</td>
                  <td>{e.marks ?? '—'}</td>
                  <td>{e.letterGrade ?? '—'}</td>
                  <td>{e.gradePoints ?? '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </section>
  );
}
