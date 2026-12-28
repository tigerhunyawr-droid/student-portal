import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function Dashboard({ onError }) {
  const [stats, setStats] = useState(null);
  const [low, setLow] = useState([]);

  useEffect(() => {
    api.stats().then(setStats).catch((e) => onError(e.message));
    api.lowAttendance().then(setLow).catch((e) => onError(e.message));
  }, [onError]);

  if (!stats) return <p>Loading dashboard...</p>;
  const cards = [
    ['Students', stats.totalStudents],
    ['Active students', stats.activeStudents],
    ['Courses', stats.totalCourses],
    ['Active enrolments', stats.activeEnrolments],
    ['Average CGPA', stats.averageCgpa],
    ['Low-attendance students', stats.lowAttendanceStudents]
  ];
  const perSemester = Object.entries(stats.enrolmentsPerSemester || {}).map(([semester, count]) => (
    <li key={semester}>Semester {semester}: {count} enrolments</li>
  ));
  return (
    <section>
      <div className="cards">
        {cards.map(([label, value]) => (
          <div className="card" key={label}>
            <span className="card-value">{value}</span>
            <span className="card-label">{label}</span>
          </div>
        ))}
      </div>
      <h2>Enrolments per semester</h2>
      {perSemester.length === 0 ? <p>No enrolments yet.</p> : <ul>{perSemester}</ul>}
      <h2>Active notices</h2>
      {(stats.activeNotices || []).length === 0 ? (
        <p>No active notices.</p>
      ) : (
        <ul>
          {(stats.activeNotices || []).map((notice) => (
            <li key={notice.id}>
              <strong>{notice.pinned ? '📌 ' : ''}{notice.title}</strong> ({notice.category})
              {' — '}{notice.body}
            </li>
          ))}
        </ul>
      )}
      <h2>Low attendance (below {stats.lowAttendanceThreshold}%)</h2>
      {low.length === 0 ? (
        <p>No student is below the attendance threshold.</p>
      ) : (
        <table>
          <thead>
            <tr><th>Student</th><th>Course</th><th>Attendance</th></tr>
          </thead>
          <tbody>
            {low.map((row) => (
              <tr className="overdue" key={`${row.studentId}-${row.courseId}`}>
                <td>{row.studentName}</td>
                <td>{row.courseCode}</td>
                <td>{row.attendancePercentage}%</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
