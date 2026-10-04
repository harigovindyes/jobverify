import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import { Application } from '../../types';
import { useAuth } from '../../context/AuthContext';

export default function HRDashboard() {
  const [applications, setApplications] = useState<Application[]>([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const { user } = useAuth();

  useEffect(() => {
    api.get('/applications/hr').then(r => setApplications(r.data)).catch(console.error).finally(() => setLoading(false));
  }, []);

  const statuses = ['ALL', 'PENDING', 'UNDER_REVIEW', 'VERIFIED', 'FLAGGED', 'REJECTED'];
  const filtered = statusFilter === 'ALL' ? applications : applications.filter(a => a.status === statusFilter);
  const count = (s: string) => applications.filter(a => a.status === s).length;

  return (
    <div className="page">
      <div className="container">
        <div className="page-header">
          <h1>HR Dashboard</h1>
          <p>Review and verify job applications</p>
        </div>

        <div className="grid-3 mb-4" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(140px, 1fr))' }}>
          {[
            { label: 'Total', val: applications.length, color: 'var(--primary)' },
            { label: 'Pending', val: count('PENDING'), color: 'var(--warning)' },
            { label: 'Under Review', val: count('UNDER_REVIEW'), color: 'var(--info)' },
            { label: 'Verified', val: count('VERIFIED'), color: 'var(--success)' },
            { label: 'Flagged', val: count('FLAGGED'), color: 'var(--danger)' },
          ].map(s => (
            <div key={s.label} className="card" style={{ textAlign: 'center', padding: '1rem' }}>
              <div style={{ fontSize: '1.75rem', fontWeight: 700, color: s.color }}>{s.val}</div>
              <div className="text-secondary text-sm">{s.label}</div>
            </div>
          ))}
        </div>

        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Applications</h2>
            <div className="flex gap-2" style={{ flexWrap: 'wrap' }}>
              {statuses.map(s => (
                <button key={s} id={`filter-${s.toLowerCase()}`}
                  className={`btn btn-sm ${statusFilter === s ? 'btn-primary' : 'btn-secondary'}`}
                  onClick={() => setStatusFilter(s)}>
                  {s.replace('_', ' ')}
                </button>
              ))}
            </div>
          </div>

          {loading && <div className="loading">Loading...</div>}

          {!loading && filtered.length === 0 && (
            <div className="empty-state">
              <h3>No applications found</h3>
              <p>Applications will appear here when candidates apply for your company's jobs</p>
            </div>
          )}

          {!loading && filtered.length > 0 && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Applicant</th>
                    <th>Job</th>
                    <th>Status</th>
                    <th>Applied On</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map(app => (
                    <tr key={app.id}>
                      <td className="font-medium">{app.applicant?.username}</td>
                      <td className="text-secondary">{app.job?.title}</td>
                      <td><StatusBadge status={app.status} /></td>
                      <td className="text-secondary text-sm">{new Date(app.appliedAt).toLocaleDateString()}</td>
                      <td>
                        <Link to={`/hr/applications/${app.id}`} className="btn btn-primary btn-sm">Review</Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
