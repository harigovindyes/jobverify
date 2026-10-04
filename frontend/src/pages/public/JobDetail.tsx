import React, { useEffect, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import { Job } from '../../types';
import { useAuth } from '../../context/AuthContext';

export default function JobDetail() {
  const { id } = useParams();
  const [job, setJob] = useState<Job | null>(null);
  const [loading, setLoading] = useState(true);
  const [applying, setApplying] = useState(false);
  const [coverLetter, setCoverLetter] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    api.get(`/jobs/${id}`).then(r => setJob(r.data)).catch(console.error).finally(() => setLoading(false));
  }, [id]);

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    setApplying(true);
    setError('');
    try {
      const res = await api.post('/applications', { jobId: String(id), coverLetter });
      setMessage('Application submitted! You can now add verification information.');
      setShowForm(false);
      setTimeout(() => navigate(`/applicant/applications/${res.data.id}/verification`), 1500);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to apply');
    } finally {
      setApplying(false);
    }
  };

  if (loading) return <div className="loading">Loading...</div>;
  if (!job) return <div className="page"><div className="container"><p>Job not found</p></div></div>;

  return (
    <div className="page">
      <div className="container">
        <div style={{ marginBottom: '1rem' }}>
          <Link to="/jobs" className="text-sm text-secondary">← Back to Jobs</Link>
        </div>

        <div className="card">
          <div className="flex justify-between items-center" style={{ flexWrap: 'wrap', gap: '1rem' }}>
            <div>
              <h1 style={{ fontSize: '1.5rem', fontWeight: 700 }}>{job.title}</h1>
              <div style={{ fontWeight: 600, color: 'var(--primary)', marginTop: '0.25rem' }}>{job.company?.name}</div>
              <div className="job-meta" style={{ marginTop: '0.5rem' }}>
                {job.location && <span>📍 {job.location}</span>}
                {job.jobType && <span>💼 {job.jobType}</span>}
                {job.salaryRange && <span>💰 {job.salaryRange}</span>}
                {job.department && <span>🏢 {job.department}</span>}
                {job.deadline && <span>⏳ Deadline: {new Date(job.deadline).toLocaleDateString()}</span>}
              </div>
            </div>
            <StatusBadge status={job.status} />
          </div>

          <hr className="divider" />

          <div className="mb-4">
            <h3 className="section-title">Job Description</h3>
            <p style={{ whiteSpace: 'pre-wrap', fontSize: '0.9rem' }}>{job.description}</p>
          </div>

          {job.requirements && (
            <div className="mb-4">
              <h3 className="section-title">Requirements</h3>
              <p style={{ whiteSpace: 'pre-wrap', fontSize: '0.9rem' }}>{job.requirements}</p>
            </div>
          )}

          {job.requiredDocuments && (
            <div className="mb-4">
              <h3 className="section-title">Required Documents for Verification</h3>
              <div className="alert alert-info" style={{ marginBottom: 0 }}>
                {job.requiredDocuments}
              </div>
            </div>
          )}

          {message && <div className="alert alert-success">{message}</div>}
          {error && <div className="alert alert-error">{error}</div>}

          {job.status === 'OPEN' && (
            <div style={{ marginTop: '1.5rem' }}>
              {!user ? (
                <p>Please <Link to="/login">login</Link> as an applicant to apply.</p>
              ) : user.role !== 'APPLICANT' ? (
                <p className="text-secondary text-sm">HR users cannot apply for jobs.</p>
              ) : !showForm ? (
                <button id="apply-btn" className="btn btn-primary btn-lg" onClick={() => setShowForm(true)}>
                  Apply for this Position
                </button>
              ) : (
                <form onSubmit={handleApply}>
                  <div className="form-group">
                    <label className="form-label">Cover Letter</label>
                    <textarea id="cover-letter" className="form-control" rows={6}
                      placeholder="Tell us why you are a good fit for this role..."
                      value={coverLetter}
                      onChange={e => setCoverLetter(e.target.value)}
                      style={{ minHeight: 160 }}
                    />
                  </div>
                  <div className="flex gap-2">
                    <button type="submit" id="submit-application" className="btn btn-primary" disabled={applying}>
                      {applying ? 'Submitting...' : 'Submit Application'}
                    </button>
                    <button type="button" className="btn btn-secondary" onClick={() => setShowForm(false)}>Cancel</button>
                  </div>
                </form>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
