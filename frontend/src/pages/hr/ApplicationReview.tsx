import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import { Application, VerificationItem } from '../../types';

export default function ApplicationReview() {
  const { id } = useParams();
  const [application, setApplication] = useState<Application | null>(null);
  const [items, setItems] = useState<VerificationItem[]>([]);
  const [loading, setLoading] = useState(true);

  // For overall application review
  const [appStatus, setAppStatus] = useState('');
  const [appComment, setAppComment] = useState('');
  const [appSaving, setAppSaving] = useState(false);
  const [appMsg, setAppMsg] = useState('');

  // For per-item review
  const [itemReview, setItemReview] = useState<{ [key: number]: { status: string; note: string } }>({});
  const [itemSaving, setItemSaving] = useState<{ [key: number]: boolean }>({});
  const [itemMsg, setItemMsg] = useState<{ [key: number]: string }>({});

  const load = () => {
    Promise.all([
      api.get(`/applications/${id}`),
      api.get(`/applications/${id}/verification`)
    ]).then(([appRes, itemRes]) => {
      setApplication(appRes.data);
      setAppStatus(appRes.data.status);
      setItems(itemRes.data);
      const reviews: any = {};
      itemRes.data.forEach((item: VerificationItem) => {
        reviews[item.id] = { status: item.status, note: item.hrNote || '' };
      });
      setItemReview(reviews);
    }).catch(console.error).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, [id]);

  const saveAppReview = async (e: React.FormEvent) => {
    e.preventDefault();
    setAppSaving(true);
    setAppMsg('');
    try {
      const res = await api.put(`/applications/${id}/review`, { status: appStatus, comment: appComment });
      setApplication(res.data);
      setAppMsg('Application status updated!');
    } catch (err: any) {
      setAppMsg(err.response?.data?.message || 'Failed to update');
    } finally {
      setAppSaving(false);
    }
  };

  const saveItemReview = async (itemId: number) => {
    setItemSaving({ ...itemSaving, [itemId]: true });
    setItemMsg({ ...itemMsg, [itemId]: '' });
    try {
      const { status, note } = itemReview[itemId];
      await api.put(`/applications/verification/${itemId}/review`, { status, note });
      setItemMsg({ ...itemMsg, [itemId]: 'Saved!' });
      load();
    } catch (err: any) {
      setItemMsg({ ...itemMsg, [itemId]: 'Failed to save' });
    } finally {
      setItemSaving({ ...itemSaving, [itemId]: false });
    }
  };

  if (loading) return <div className="loading">Loading application...</div>;
  if (!application) return <div className="page"><div className="container"><p>Not found</p></div></div>;

  return (
    <div className="page">
      <div className="container">
        <div style={{ marginBottom: '1rem' }}>
          <Link to="/hr/dashboard" className="text-sm text-secondary">← Back to HR Dashboard</Link>
        </div>

        <div className="page-header">
          <h1>Review: {application.applicant?.username}</h1>
          <p>Applied for: <strong>{application.job?.title}</strong> at {application.job?.company?.name}</p>
        </div>

        <div className="grid-2">
          {/* Applicant Profile Info */}
          <div className="card">
            <h3 className="card-title">Applicant Info</h3>
            <div className="text-sm" style={{ marginTop: '0.5rem' }}>
              <div className="mb-2"><strong>Username:</strong> {application.applicant?.username}</div>
              <div className="mb-2"><strong>Email:</strong> {application.applicant?.email}</div>
              {application.applicant?.profile && (
                <>
                  <div className="mb-2"><strong>Name:</strong> {application.applicant.profile.fullName}</div>
                  <div className="mb-2"><strong>Phone:</strong> {application.applicant.profile.phone}</div>
                  <div className="mb-2"><strong>Title:</strong> {application.applicant.profile.currentJobTitle}</div>
                  <div className="mb-2"><strong>Experience:</strong> {application.applicant.profile.totalExperience}</div>
                  <div className="mb-2"><strong>Skills:</strong> {application.applicant.profile.skills}</div>
                </>
              )}
            </div>
          </div>

          {/* Cover Letter */}
          <div className="card">
            <h3 className="card-title">Cover Letter</h3>
            <p className="text-sm" style={{ whiteSpace: 'pre-wrap', marginTop: '0.5rem' }}>
              {application.coverLetter || <span className="text-secondary">Not provided</span>}
            </p>
          </div>
        </div>

        {/* Overall Status Update */}
        <div className="card" style={{ marginTop: '1.5rem' }}>
          <h3 className="card-title">Update Application Status</h3>
          <form onSubmit={saveAppReview} style={{ marginTop: '1rem' }}>
            <div className="grid-2">
              <div className="form-group">
                <label className="form-label">Current Status</label>
                <select id="app-status" className="form-control" value={appStatus}
                  onChange={e => setAppStatus(e.target.value)}>
                  {['PENDING', 'UNDER_REVIEW', 'VERIFIED', 'FLAGGED', 'REJECTED'].map(s => (
                    <option key={s} value={s}>{s.replace('_', ' ')}</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Comment to Applicant (optional)</label>
                <input id="app-comment" className="form-control" type="text"
                  placeholder="Feedback or reason..."
                  value={appComment}
                  onChange={e => setAppComment(e.target.value)} />
              </div>
            </div>
            {appMsg && <div className={`alert ${appMsg.includes('Failed') ? 'alert-error' : 'alert-success'}`}>{appMsg}</div>}
            <button type="submit" id="save-app-status" className="btn btn-primary" disabled={appSaving}>
              {appSaving ? 'Saving...' : 'Update Status'}
            </button>
          </form>
        </div>

        {/* Verification Items */}
        <div className="card" style={{ marginTop: '1.5rem' }}>
          <h3 className="card-title">Verification Items ({items.length})</h3>

          {items.length === 0 ? (
            <div className="empty-state">
              <p>No verification items submitted yet.</p>
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', marginTop: '1rem' }}>
              {items.map(item => (
                <div key={item.id} style={{ border: '1px solid var(--border)', borderRadius: 'var(--radius-md)', padding: '1rem' }}>
                  <div className="flex justify-between items-center" style={{ flexWrap: 'wrap', gap: '0.5rem' }}>
                    <div>
                      <span className="badge badge-outline" style={{ marginRight: '0.5rem' }}>{item.itemType}</span>
                      <StatusBadge status={item.status} />
                    </div>
                    {item.documentOriginalName && (
                      <a href={`/api/documents/download/${item.id}`} target="_blank" rel="noreferrer"
                        className="btn btn-secondary btn-sm">
                        📎 {item.documentOriginalName}
                      </a>
                    )}
                  </div>

                  {item.submittedInfo && (
                    <p className="text-sm" style={{ marginTop: '0.5rem', whiteSpace: 'pre-wrap' }}>
                      {item.submittedInfo}
                    </p>
                  )}

                  <div className="grid-2" style={{ marginTop: '1rem' }}>
                    <div className="form-group">
                      <label className="form-label">Verification Decision</label>
                      <select className="form-control"
                        value={itemReview[item.id]?.status || 'PENDING'}
                        onChange={e => setItemReview({
                          ...itemReview,
                          [item.id]: { ...itemReview[item.id], status: e.target.value }
                        })}>
                        <option value="PENDING">PENDING</option>
                        <option value="VERIFIED">VERIFIED</option>
                        <option value="FLAGGED">FLAGGED</option>
                      </select>
                    </div>
                    <div className="form-group">
                      <label className="form-label">HR Note</label>
                      <input className="form-control" type="text"
                        placeholder="Note or reason..."
                        value={itemReview[item.id]?.note || ''}
                        onChange={e => setItemReview({
                          ...itemReview,
                          [item.id]: { ...itemReview[item.id], note: e.target.value }
                        })} />
                    </div>
                  </div>

                  {itemMsg[item.id] && (
                    <div className={`alert ${itemMsg[item.id] === 'Saved!' ? 'alert-success' : 'alert-error'}`} style={{ marginBottom: '0.5rem' }}>
                      {itemMsg[item.id]}
                    </div>
                  )}

                  <button className="btn btn-primary btn-sm"
                    disabled={itemSaving[item.id]}
                    onClick={() => saveItemReview(item.id)}>
                    {itemSaving[item.id] ? 'Saving...' : 'Save Decision'}
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
