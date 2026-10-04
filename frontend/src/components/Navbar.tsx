import React from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const isActive = (path: string) => location.pathname === path ? 'nav-link active' : 'nav-link';

  return (
    <nav className="navbar">
      <div className="container">
        <Link to="/" className="navbar-brand">
          ✓ <span>JobVerify</span>
        </Link>

        <div className="navbar-nav">
          <Link to="/jobs" className={isActive('/jobs')}>Browse Jobs</Link>

          {isAuthenticated && user?.role === 'APPLICANT' && (
            <>
              <Link to="/applicant/dashboard" className={isActive('/applicant/dashboard')}>Dashboard</Link>
              <Link to="/applicant/profile" className={isActive('/applicant/profile')}>Profile</Link>
              <Link to="/applicant/applications" className={isActive('/applicant/applications')}>My Applications</Link>
            </>
          )}

          {isAuthenticated && user?.role === 'HR' && (
            <>
              <Link to="/hr/dashboard" className={isActive('/hr/dashboard')}>Dashboard</Link>
              <Link to="/hr/jobs" className={isActive('/hr/jobs')}>Jobs</Link>
              <Link to="/hr/applications" className={isActive('/hr/applications')}>Applications</Link>
              <Link to="/hr/company" className={isActive('/hr/company')}>Company</Link>
            </>
          )}
        </div>

        <div className="navbar-user">
          {isAuthenticated ? (
            <>
              <span className="user-badge">{user?.role}</span>
              <span className="text-sm text-secondary">{user?.username}</span>
              <button className="btn btn-secondary btn-sm" onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-secondary btn-sm">Login</Link>
              <Link to="/register" className="btn btn-primary btn-sm">Register</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}
