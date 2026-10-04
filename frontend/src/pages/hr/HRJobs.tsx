import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import ConfirmDialog from '../../components/ConfirmDialog';
import { Job } from '../../types';

export default function HRJobs() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', requirements: '', location: '', jobType: 'FULL_TIME', salaryRange: '', department: '', deadline: '', requiredDocuments: '' });
  const [saving, setSaving] = useState(false);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');
  const [companyProfileRequired, setCompanyProfileRequired] = useState(false);
  const [jobToDelete, setJobToDelete] = useState<Job | null>(null);
  const [deletingJob, setDeletingJob] = useState(false);
  const [deleteError, setDeleteError] = useState('');

  const loadJobs = () => {
    api.get('/jobs/my')
      .then(r => setJobs(r.data))
      .catch(err => {
        const message = err.response?.data?.message || 'Unable to load your jobs';
        setCompanyProfileRequired(message.includes('company profile'));
        setError(message);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => { loadJobs(); }, []);

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setMsg('');
    setError('');
    setCompanyProfileRequired(false);
    try {
      await api.post('/jobs', form);
      setMsg('Job created successfully!');
      setShowForm(false);
      setForm({ title: '', description: '', requirements: '', location: '', jobType: 'FULL_TIME', salaryRange: '', department: '', deadline: '', requiredDocuments: '' });
      loadJobs();
    } catch (err: any) {
      const message = err.response?.data?.message || 'Failed to create job';
      setCompanyProfileRequired(message.includes('company profile'));
      setError(message);
    } finally {
      setSaving(false);
    }
  };

  const toggleStatus = async (job: Job) => {
    const newStatus = job.status === 'OPEN' ? 'CLOSED' : 'OPEN';
    try {
      await api.put(`/jobs/${job.id}`, { ...job, status: newStatus });
      loadJobs();
    } catch (err) { console.error(err); }
  };

  const deleteJob = async () => {
    if (!jobToDelete) return;
    setDeletingJob(true);
    setDeleteError('');
    try {
      await api.delete(`/jobs/${jobToDelete.id}`);
      setJobs(current => current.filter(job => job.id !== jobToDelete.id));
      setJobToDelete(null);
      setMsg('Job post and its applications were deleted.');
    } catch (err: any) {
      setDeleteError(err.response?.data?.message || 'Unable to delete this job post');
    } finally {
      setDeletingJob(false);
    }
  };

  const f = (key: string) => ({
    value: (form as any)[key],
    onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) =>
      setForm({ ...form, [key]: e.target.value })
  });

  return (
    <div className="page">
      <div className="container">
        <div className="page-header">
          <h1>Manage Jobs</h1>
          <button id="new-job-btn" className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
            {showForm ? 'Cancel' : '+ Post New Job'}
          </button>
        </div>

        {msg && <div className="alert alert-success">{msg}</div>}
        {error && <div className="alert alert-error">
          {error}
          {companyProfileRequired && <> <Link to="/hr/company">Create your company profile</Link>.</>}
        </div>}

        {showForm && (
          <div className="card" style={{ marginBottom: '1.5rem' }}>
            <h3 className="card-title">Post a New Job</h3>
            <form onSubmit={handleCreate} style={{ marginTop: '1rem' }}>
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Job Title *</label>
                  <input id="job-title" className="form-control" type="text" placeholder="e.g. Backend Developer" required {...f('title')} />
                </div>
                <div className="form-group">
                  <label className="form-label">Department</label>
                  <input id="job-dept" className="form-control" type="text" placeholder="Engineering" {...f('department')} />
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Description *</label>
                <textarea id="job-desc" className="form-control" rows={4} required placeholder="Describe the role and responsibilities..." {...f('description')} />
              </div>
              <div className="form-group">
                <label className="form-label">Requirements</label>
                <textarea id="job-req" className="form-control" rows={3} placeholder="Required qualifications and skills..." {...f('requirements')} />
              </div>
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input id="job-loc" className="form-control" type="text" placeholder="Bangalore, India / Remote" {...f('location')} />
                </div>
                <div className="form-group">
                  <label className="form-label">Job Type</label>
                  <select id="job-type" className="form-control" {...f('jobType')}>
                    <option value="FULL_TIME">Full Time</option>
                    <option value="PART_TIME">Part Time</option>
                    <option value="CONTRACT">Contract</option>
                    <option value="INTERNSHIP">Internship</option>
                  </select>
                </div>
              </div>
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Salary Range</label>
                  <input id="job-salary" className="form-control" type="text" placeholder="₹8L - ₹15L per annum" {...f('salaryRange')} />
                </div>
                <div className="form-group">
                  <label className="form-label">Application Deadline</label>
                  <input id="job-deadline" className="form-control" type="date" {...f('deadline')} />
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Required Verification Documents</label>
                <input id="job-docs" className="form-control" type="text" placeholder="Degree certificate, Experience letter, ID proof" {...f('requiredDocuments')} />
              </div>
              <button type="submit" id="create-job-submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Creating...' : 'Create Job'}
              </button>
            </form>
          </div>
        )}

        {loading && <div className="loading">Loading jobs...</div>}

        {!loading && jobs.length === 0 && (
          <div className="empty-state">
            <h3>No jobs posted yet</h3>
            <p>Create your first job listing to start receiving applications</p>
          </div>
        )}

        <div className="jobs-grid">
          {jobs.map(job => (
            <div key={job.id} className="job-card">
              <div className="flex justify-between items-center">
                <h3>{job.title}</h3>
                <StatusBadge status={job.status} />
              </div>
              <div className="job-meta">
                {job.location && <span>📍 {job.location}</span>}
                {job.jobType && <span>💼 {job.jobType}</span>}
                {job.department && <span>🏢 {job.department}</span>}
                {job.deadline && <span>⏳ {new Date(job.deadline).toLocaleDateString()}</span>}
              </div>
              <p className="text-sm text-secondary" style={{ marginTop: '0.5rem', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                {job.description}
              </p>
              <div className="flex gap-2" style={{ marginTop: '1rem' }}>
                <button className="btn btn-secondary btn-sm" onClick={() => toggleStatus(job)}>
                  {job.status === 'OPEN' ? 'Close Job' : 'Reopen Job'}
                </button>
                <button className="btn btn-danger btn-sm" onClick={() => {
                  setDeleteError('');
                  setJobToDelete(job);
                }}>
                  Delete Job
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
      {jobToDelete && (
        <ConfirmDialog
          title="Delete job post?"
          description={`Delete "${jobToDelete.title}"? This permanently deletes its applications, verification items, and uploaded documents. This cannot be undone.`}
          confirmLabel="Delete job post"
          isBusy={deletingJob}
          error={deleteError}
          onConfirm={deleteJob}
          onCancel={() => {
            if (!deletingJob) {
              setJobToDelete(null);
              setDeleteError('');
            }
          }}
        />
      )}
    </div>
  );
}
