import React from 'react';
import { Application, VerificationItem } from '../types';

type AppStatus = Application['status'];
type VerifStatus = VerificationItem['status'];

interface BadgeProps {
  status: AppStatus | VerifStatus | 'OPEN' | 'CLOSED';
}

const statusMap: Record<string, { label: string; className: string }> = {
  PENDING: { label: 'Pending', className: 'badge-pending' },
  UNDER_REVIEW: { label: 'Under Review', className: 'badge-under-review' },
  VERIFIED: { label: 'Verified', className: 'badge-verified' },
  FLAGGED: { label: 'Flagged', className: 'badge-flagged' },
  REJECTED: { label: 'Rejected', className: 'badge-rejected' },
  OPEN: { label: 'Open', className: 'badge-open' },
  CLOSED: { label: 'Closed', className: 'badge-closed' },
};

export default function StatusBadge({ status }: BadgeProps) {
  const info = statusMap[status] || { label: status, className: 'badge-pending' };
  return <span className={`badge ${info.className}`}>{info.label}</span>;
}
