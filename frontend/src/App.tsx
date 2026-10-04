import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';

// Public pages
import Landing from './pages/public/Landing';
import Login from './pages/public/Login';
import Register from './pages/public/Register';
import JobList from './pages/public/JobList';
import JobDetail from './pages/public/JobDetail';

// Applicant pages
import ApplicantDashboard from './pages/applicant/ApplicantDashboard';
import Profile from './pages/applicant/Profile';
import ApplicationDetail from './pages/applicant/ApplicationDetail';
import VerificationSubmit from './pages/applicant/VerificationSubmit';

// HR pages
import HRDashboard from './pages/hr/HRDashboard';
import HRJobs from './pages/hr/HRJobs';
import ApplicationReview from './pages/hr/ApplicationReview';
import CompanyProfile from './pages/hr/CompanyProfile';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Navbar />
        <Routes>
          {/* Public */}
          <Route path="/" element={<Landing />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/jobs" element={<JobList />} />
          <Route path="/jobs/:id" element={<JobDetail />} />

          {/* Applicant (protected) */}
          <Route path="/applicant/dashboard" element={
            <ProtectedRoute role="APPLICANT"><ApplicantDashboard /></ProtectedRoute>
          } />
          <Route path="/applicant/profile" element={
            <ProtectedRoute role="APPLICANT"><Profile /></ProtectedRoute>
          } />
          <Route path="/applicant/applications/:id" element={
            <ProtectedRoute role="APPLICANT"><ApplicationDetail /></ProtectedRoute>
          } />
          <Route path="/applicant/applications/:id/verification" element={
            <ProtectedRoute role="APPLICANT"><VerificationSubmit /></ProtectedRoute>
          } />

          {/* HR (protected) */}
          <Route path="/hr/dashboard" element={
            <ProtectedRoute role="HR"><HRDashboard /></ProtectedRoute>
          } />
          <Route path="/hr/jobs" element={
            <ProtectedRoute role="HR"><HRJobs /></ProtectedRoute>
          } />
          <Route path="/hr/company" element={
            <ProtectedRoute role="HR"><CompanyProfile /></ProtectedRoute>
          } />
          <Route path="/hr/applications/:id" element={
            <ProtectedRoute role="HR"><ApplicationReview /></ProtectedRoute>
          } />

          {/* Catch-all */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
