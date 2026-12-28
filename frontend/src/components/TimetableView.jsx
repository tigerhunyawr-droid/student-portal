import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];

export default function TimetableView({ onError }) {
  const [semester, setSemester] = useState(1);
  const [slots, setSlots] = useState([]);
  const [courses, setCourses] = useState([]);
  const [form, setForm] = useState({ courseId: '', dayOfWeek: 'MONDAY', startTime: '09:00', endTime: '10:00', room: '', semester: 1 });

  const load = (sem) => {
    api.timetable(sem).then(setSlots).catch((e) => onError(e.message));
    api.listCourses().then((page) => setCourses(page.content)).catch((e) => onError(e.message));
  };

  useEffect(() => { load(semester); }, [semester]); // eslint-disable-line react-hooks/exhaustive-deps

  const add = (e) => {
    e.preventDefault();
    api.addSlot({ ...form, courseId: Number(form.courseId), semester: Number(form.semester) })
      .then(() => load(semester))
      .catch((err) => onError(err.message));
  };

  return (
    <section>
      <div className="form">
        <label>Semester
          <input type="number" min="1" max="12" value={semester}
            onChange={(e) => setSemester(Number(e.target.value) || 1)} />
        </label>
      </div>
      {DAYS.map((day) => {
        const daySlots = slots.filter((s) => s.dayOfWeek === day);
        if (daySlots.length === 0) return null;
        return (
          <section key={day}>
            <h2>{day}</h2>
            <table>
              <thead><tr><th>Time</th><th>Course</th><th>Room</th></tr></thead>
              <tbody>
                {daySlots.map((s) => (
                  <tr key={s.id}>
                    <td>{s.startTime} – {s.endTime}</td>
                    <td>{s.courseCode} — {s.courseTitle}</td>
                    <td>{s.room || '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>
        );
      })}
      {slots.length === 0 && <p>No classes scheduled for semester {semester} yet.</p>}
      <h2>Add a class slot</h2>
      <form className="form" onSubmit={add}>
        <select value={form.courseId} required
          onChange={(e) => setForm({ ...form, courseId: e.target.value })}>
          <option value="">Select course</option>
          {courses.map((c) => <option key={c.id} value={c.id}>{c.code} — {c.title}</option>)}
        </select>
        <select value={form.dayOfWeek} onChange={(e) => setForm({ ...form, dayOfWeek: e.target.value })}>
          {DAYS.map((d) => <option key={d} value={d}>{d}</option>)}
        </select>
        <input type="time" value={form.startTime} required
          onChange={(e) => setForm({ ...form, startTime: e.target.value })} />
        <input type="time" value={form.endTime} required
          onChange={(e) => setForm({ ...form, endTime: e.target.value })} />
        <input placeholder="Room" value={form.room}
          onChange={(e) => setForm({ ...form, room: e.target.value })} />
        <button type="submit">Add slot</button>
      </form>
      <p>Overlapping slots for the same course — or the same room — on the same day are rejected.</p>
    </section>
  );
}
