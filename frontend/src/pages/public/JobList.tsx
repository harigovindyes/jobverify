import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import { Job } from '../../types';

export default function JobList() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    api.get('/jobs').then(r => setJobs(r.data)).catch(console.error).finally(() => setLoading(false));
  }, []);

  const filtered = jobs.filter(j =>
    j.title.toLowerCase().includes(search.toLowerCase()) ||
    j.company?.name?.toLowerCase().includes(search.toLowerCase()) ||
    j.location?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="page">
      <div className="container">
        <div className="page-header">
          <h1>Available Jobs</h1>
          <p>Browse open positions and apply</p>
        </div>

        <div className="form-group" style={{ maxWidth: 400 }}>
          <input
            id="job-search"
            className="form-control"
            type="text"
            placeholder="Search by title, company, or location..."
            value={search}
            onChange={e => setSearch(e.target.value)}
          />
        </div>

        {loading && <div className="loading">Loading jobs...</div>}

        {!loading && filtered.length === 0 && (
          <div className="empty-state">
            <h3>No jobs found</h3>
            <p>Try adjusting your search terms</p>
          </div>
        )}

        <div className="jobs-grid">
          {filtered.map(job => (
            <div key={job.id} className="job-card" onClick={() => navigate(`/jobs/${job.id}`)}>
              <div className="flex justify-between items-center">
                <h3>{job.title}</h3>
                <StatusBadge status={job.status} />
              </div>
              <div style={{ fontWeight: 600, fontSize: '0.9rem', color: 'var(--primary)', marginTop: '0.15rem' }}>
                {job.company?.name}
              </div>
              <div className="job-meta">
                {job.location && <span>📍 {job.location}</span>}
                {job.jobType && <span>💼 {job.jobType}</span>}
                {job.salaryRange && <span>💰 {job.salaryRange}</span>}
                {job.department && <span>🏢 {job.department}</span>}
                {job.deadline && <span>⏳ Deadline: {new Date(job.deadline).toLocaleDateString()}</span>}
              </div>
              <p className="text-sm text-secondary mt-2" style={{ display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                {job.description}
              </p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
