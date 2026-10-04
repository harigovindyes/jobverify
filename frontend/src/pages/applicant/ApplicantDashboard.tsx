import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import ConfirmDialog from '../../components/ConfirmDialog';
import { Application } from '../../types';
import { useAuth } from '../../context/AuthContext';

export default function ApplicantDashboard() {
  const [applications, setApplications] = useState<Application[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [applicationToDelete, setApplicationToDelete] = useState<Application | null>(null);
  const [deletingApplicationId, setDeletingApplicationId] = useState<number | null>(null);
  const [deleteError, setDeleteError] = useState('');
  const { user } = useAuth();

  useEffect(() => {
    api.get('/applications/my').then(r => setApplications(r.data)).catch(console.error).finally(() => setLoading(false));
  }, []);

  const statusCount = (status: string) => applications.filter(a => a.status === status).length;

  const deleteApplication = async () => {
    if (!applicationToDelete) return;
    setDeletingApplicationId(applicationToDelete.id);
    setDeleteError('');
    try {
      await api.delete(`/applications/${applicationToDelete.id}`);
      setApplications(current => current.filter(item => item.id !== applicationToDelete.id));
      setApplicationToDelete(null);
    } catch (err: any) {
      setDeleteError(err.response?.data?.message || 'Unable to delete this application');
    } finally {
      setDeletingApplicationId(null);
    }
  };

  return (
    <div className="page">
      <div className="container">
        <div className="page-header">
          <h1>Welcome, {user?.username}!</h1>
          <p>Track your job applications and verification status</p>
        </div>

        <div className="grid-3 mb-4">
          <div className="card" style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--primary)' }}>{applications.length}</div>
            <div className="text-secondary text-sm">Total Applications</div>
          </div>
          <div className="card" style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--info)' }}>{statusCount('UNDER_REVIEW')}</div>
            <div className="text-secondary text-sm">Under Review</div>
          </div>
          <div className="card" style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--success)' }}>{statusCount('VERIFIED')}</div>
            <div className="text-secondary text-sm">Verified</div>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h2 className="card-title">Recent Applications</h2>
            <Link to="/jobs" className="btn btn-primary btn-sm">Browse Jobs</Link>
          </div>

          {error && <div className="alert alert-error">{error}</div>}
          {loading && <div className="loading">Loading...</div>}

          {!loading && applications.length === 0 && (
            <div className="empty-state">
              <h3>No applications yet</h3>
              <p>Browse available jobs and apply to get started</p>
              <Link to="/jobs" className="btn btn-primary mt-3">Browse Jobs</Link>
            </div>
          )}

          {!loading && applications.length > 0 && (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Job Title</th>
                    <th>Company</th>
                    <th>Status</th>
                    <th>Applied On</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {applications.map(app => (
                    <tr key={app.id}>
                      <td className="font-medium">{app.job?.title}</td>
                      <td className="text-secondary">{app.job?.company?.name}</td>
                      <td><StatusBadge status={app.status} /></td>
                      <td className="text-secondary text-sm">{new Date(app.appliedAt).toLocaleDateString()}</td>
                      <td>
                        <div className="flex gap-2">
                          <Link to={`/applicant/applications/${app.id}`} className="btn btn-secondary btn-sm">View</Link>
                          {app.status !== 'VERIFIED' && app.status !== 'REJECTED' && (
                            <button className="btn btn-secondary btn-sm" onClick={() => {
                              setDeleteError('');
                              setApplicationToDelete(app);
                            }}>
                              Delete
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
      {applicationToDelete && (
        <ConfirmDialog
          title="Delete application?"
          description={`Delete your application for ${applicationToDelete.job?.title || 'this job'}? This also removes its verification items and uploaded documents.`}
          confirmLabel="Delete application"
          isBusy={deletingApplicationId === applicationToDelete.id}
          error={deleteError}
          onConfirm={deleteApplication}
          onCancel={() => {
            if (deletingApplicationId === null) {
              setApplicationToDelete(null);
              setDeleteError('');
            }
          }}
        />
      )}
    </div>
  );
}
