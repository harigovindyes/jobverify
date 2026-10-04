import React, { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

interface Props {
  role: 'APPLICANT' | 'HR';
  children: ReactNode;
}

export default function ProtectedRoute({ role, children }: Props) {
  const { user, isAuthenticated } = useAuth();

  if (!isAuthenticated) return <Navigate to="/login" />;
  if (user?.role !== role) return <Navigate to="/" />;

  return <>{children}</>;
}
