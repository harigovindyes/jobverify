import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function Landing() {
  const { isAuthenticated, user } = useAuth();

  return (
    <main>
      <div className="container">
        <div className="landing-hero">
          <h1>Job Applicant <span>Profile Verification</span> System</h1>
          <p>
            A streamlined platform for job applicants to submit their credentials and for HR teams
            to systematically verify application information.
          </p>
          <div className="landing-actions">
            {!isAuthenticated ? (
              <>
                <Link to="/register" className="btn btn-primary btn-lg">Get Started</Link>
                <Link to="/jobs" className="btn btn-secondary btn-lg">Browse Jobs</Link>
              </>
            ) : user?.role === 'APPLICANT' ? (
              <>
                <Link to="/applicant/dashboard" className="btn btn-primary btn-lg">My Dashboard</Link>
                <Link to="/jobs" className="btn btn-secondary btn-lg">Browse Jobs</Link>
              </>
            ) : (
              <>
                <Link to="/hr/dashboard" className="btn btn-primary btn-lg">HR Dashboard</Link>
                <Link to="/hr/jobs" className="btn btn-secondary btn-lg">Manage Jobs</Link>
              </>
            )}
          </div>
        </div>

        <div className="features-grid">
          <div className="feature-card">
            <div className="feature-icon">📋</div>
            <h3>Apply with Confidence</h3>
            <p>Applicants submit their profile, cover letter, and relevant verification documents in one place.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">🔍</div>
            <h3>Structured Verification</h3>
            <p>HR reviews each submitted item — education, experience, resume — and marks it verified or flagged.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">✅</div>
            <h3>Clear Status Tracking</h3>
            <p>Applicants always know where they stand: Pending, Under Review, Verified, Flagged, or Rejected.</p>
          </div>
        </div>

        <section style={{ marginTop: '3rem', padding: '2rem', background: 'var(--surface)', border: '1px solid var(--border)', borderRadius: 'var(--radius-lg)' }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center', gap: '2rem' }}>
            <div>
              <p className="text-sm text-secondary" style={{ marginBottom: '0.5rem' }}>FOR EMPLOYERS</p>
              <h2 className="section-title" style={{ marginBottom: '0.75rem' }}>Build your team with confidence.</h2>
              <p className="text-secondary" style={{ maxWidth: '36rem' }}>
                Post a role, review applications in one place, and make informed decisions with a clear verification workflow.
              </p>
            </div>
            {!isAuthenticated ? (
              <Link to="/register" className="btn btn-primary">Get started as an employer</Link>
            ) : user?.role === 'HR' ? (
              <Link to="/hr/jobs" className="btn btn-primary">Post or manage jobs</Link>
            ) : (
              <Link to="/jobs" className="btn btn-primary">Explore open jobs</Link>
            )}
          </div>
        </section>
      </div>
    </main>
  );
}
