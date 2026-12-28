import { useEffect, useState } from 'react';
import { api } from '../api/client.js';

export default function NoticeList({ onError }) {
  const [notices, setNotices] = useState([]);
  const [form, setForm] = useState({ title: '', body: '', category: 'GENERAL', pinned: false, expiresAt: '' });

  const load = () => api.listNotices().then(setNotices).catch((e) => onError(e.message));

  useEffect(() => { load(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const create = (e) => {
    e.preventDefault();
    api.createNotice({ ...form, expiresAt: form.expiresAt || null })
      .then(() => { setForm({ title: '', body: '', category: 'GENERAL', pinned: false, expiresAt: '' }); load(); })
      .catch((err) => onError(err.message));
  };

  return (
    <section>
      <form className="form" onSubmit={create}>
        <input placeholder="Title" value={form.title} required
          onChange={(e) => setForm({ ...form, title: e.target.value })} />
        <input placeholder="Notice text" value={form.body} required
          onChange={(e) => setForm({ ...form, body: e.target.value })} />
        <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
          <option value="EXAM">Exam</option>
          <option value="CLASS">Class</option>
          <option value="EVENT">Event</option>
          <option value="GENERAL">General</option>
        </select>
        <label>
          <input type="checkbox" checked={form.pinned}
            onChange={(e) => setForm({ ...form, pinned: e.target.checked })} /> Pinned
        </label>
        <input type="date" value={form.expiresAt}
          onChange={(e) => setForm({ ...form, expiresAt: e.target.value })} />
        <button type="submit">Post notice</button>
      </form>
      {notices.length === 0 ? (
        <p>No active notices.</p>
      ) : (
        <ul>
          {notices.map((notice) => (
            <li key={notice.id}>
              <strong>{notice.pinned ? '📌 ' : ''}{notice.title}</strong> ({notice.category})
              {' — '}{notice.body}
              {notice.expiresAt ? ` (until ${notice.expiresAt})` : ' (no expiry)'}
              {' '}<button type="button" onClick={() => api.deleteNotice(notice.id).then(load).catch((err) => onError(err.message))}>Delete</button>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
