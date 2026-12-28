import { useEffect, useState } from 'react';
import { api } from './api/client.js';
import Dashboard from './components/Dashboard.jsx';
import StudentList from './components/StudentList.jsx';
import CourseList from './components/CourseList.jsx';
import AttendanceList from './components/AttendanceList.jsx';
import TimetableView from './components/TimetableView.jsx';
import NoticeList from './components/NoticeList.jsx';

const TABS = ['Dashboard', 'Students', 'Courses', 'Attendance', 'Timetable', 'Notices'];

export default function App() {
  const [tab, setTab] = useState('Dashboard');
  const [error, setError] = useState('');

  useEffect(() => {
    setError('');
  }, [tab]);

  return (
    <div className="app">
      <header>
        <h1>Student Portal</h1>
        <p>Students, courses, enrolments, attendance, grades and CGPA — one place.</p>
      </header>
      <nav>
        {TABS.map((name) => (
          <button key={name} className={tab === name ? 'active' : ''} onClick={() => setTab(name)}>
            {name}
          </button>
        ))}
      </nav>
      {error && <div className="error">{error}</div>}
      <main>
        {tab === 'Dashboard' && <Dashboard onError={setError} />}
        {tab === 'Students' && <StudentList onError={setError} />}
        {tab === 'Courses' && <CourseList onError={setError} />}
        {tab === 'Attendance' && <AttendanceList onError={setError} />}
        {tab === 'Timetable' && <TimetableView onError={setError} />}
        {tab === 'Notices' && <NoticeList onError={setError} />}
      </main>
    </div>
  );
}
