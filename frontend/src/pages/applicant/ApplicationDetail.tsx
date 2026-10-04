import React, { useEffect, useState } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import api from '../../api/axios';
import StatusBadge from '../../components/StatusBadge';
import ConfirmDialog from '../../components/ConfirmDialog';
import { Application, VerificationItem } from '../../types';

export default function ApplicationDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [application, setApplication] = useState<Application | null>(null);
  const [items, setItems] = useState<VerificationItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [editingCoverLetter, setEditingCoverLetter] = useState(false);
  const [coverLetterDraft, setCoverLetterDraft] = useState('');
  const [savingCoverLetter, setSavingCoverLetter] = useState(false);
  const [editingItemId, setEditingItemId] = useState<number | null>(null);
  const [itemDraft, setItemDraft] = useState({ itemType: '', submittedInfo: '' });
  const [itemFile, setItemFile] = useState<File | null>(null);
  const [savingItem, setSavingItem] = useState(false);
  const [error, setError] = useState('');
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [deletingApplication, setDeletingApplication] = useState(false);
  const [deleteError, setDeleteError] = useState('');

  const load = () => {
    Promise.all([
      api.get(`/applications/${id}`),
      api.get(`/applications/${id}/verification`)
    ]).then(([appRes, itemRes]) => {
      setApplication(appRes.data);
      setItems(itemRes.data);
    }).catch((err) => {
      console.error(err);
      setError(err.response?.data?.message || 'Unable to load this application');
    }).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, [id]);

  const canEdit = application?.status !== 'VERIFIED' && application?.status !== 'REJECTED';

  const saveCoverLetter = async (e: React.FormEvent) => {
    e.preventDefault();
    setSavingCoverLetter(true);
    setError('');
    try {
      const response = await api.put(`/applications/${id}`, { coverLetter: coverLetterDraft });
      setApplication(response.data);
      setEditingCoverLetter(false);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to update the cover letter');
    } finally {
      setSavingCoverLetter(false);
    }
  };

  const startEditingItem = (item: VerificationItem) => {
    setEditingItemId(item.id);
    setItemDraft({ itemType: item.itemType, submittedInfo: item.submittedInfo || '' });
    setItemFile(null);
  };

  const saveItem = async (e: React.FormEvent) => {
    e.preventDefault();
    if (editingItemId === null) return;

    setSavingItem(true);
    setError('');
    try {
      const formData = new FormData();
      formData.append('itemType', itemDraft.itemType);
      formData.append('submittedInfo', itemDraft.submittedInfo);
      if (itemFile) formData.append('file', itemFile);
      await api.put(`/applications/verification/${editingItemId}`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      setEditingItemId(null);
      setItemFile(null);
      load();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to update this verification item');
    } finally {
      setSavingItem(false);
    }
  };

  const deleteApplication = async () => {
    if (!application) return;
    setDeletingApplication(true);
    setDeleteError('');
    try {
      await api.delete(`/applications/${id}`);
      navigate('/applicant/dashboard');
    } catch (err: any) {
      setDeleteError(err.response?.data?.message || 'Unable to delete this application');
    } finally {
      setDeletingApplication(false);
    }
  };

  if (loading) return <div className="loading">Loading application...</div>;
  if (!application) return <div className="page"><div className="container"><p>Application not found</p></div></div>;

  return (
    <div className="page">
      <div className="container">
        <div style={{ marginBottom: '1rem' }}>
          <Link to="/applicant/dashboard" className="text-sm text-secondary">← Back to Dashboard</Link>
        </div>

        <div className="page-header">
          <h1>{application.job?.title}</h1>
          <p>{application.job?.company?.name}</p>
          {canEdit && (
            <button className="btn btn-secondary btn-sm" style={{ marginTop: '0.75rem' }}
              onClick={() => {
                setDeleteError('');
                setShowDeleteConfirm(true);
              }}>
              Delete Application
            </button>
          )}
        </div>

        {error && <div className="alert alert-error">{error}</div>}
        <div className="alert alert-info">
          {canEdit
            ? 'You can edit this application and its verification items until HR finalizes the decision.'
            : 'This application has been finalized and can no longer be edited.'}
        </div>

        <div className="grid-2">
          <div className="card">
            <h3 className="card-title">Application Status</h3>
            <div style={{ marginTop: '0.5rem' }}>
              <StatusBadge status={application.status} />
            </div>
            <div className="text-sm text-secondary" style={{ marginTop: '0.75rem' }}>
              Applied on: {new Date(application.appliedAt).toLocaleDateString()}
            </div>
            {application.hrComment && (
              <div className="alert alert-info" style={{ marginTop: '1rem' }}>
                <strong>HR Comment:</strong> {application.hrComment}
              </div>
            )}
          </div>

          <div className="card">
            <div className="card-header">
              <h3 className="card-title">Cover Letter</h3>
              {canEdit && !editingCoverLetter && (
                <button className="btn btn-secondary btn-sm" onClick={() => {
                  setCoverLetterDraft(application.coverLetter || '');
                  setEditingCoverLetter(true);
                }}>Edit</button>
              )}
            </div>
            {editingCoverLetter ? (
              <form onSubmit={saveCoverLetter}>
                <textarea className="form-control" rows={6} value={coverLetterDraft}
                  onChange={e => setCoverLetterDraft(e.target.value)} />
                <div className="flex gap-2" style={{ marginTop: '0.75rem' }}>
                  <button type="submit" className="btn btn-primary btn-sm" disabled={savingCoverLetter}>
                    {savingCoverLetter ? 'Saving...' : 'Save Changes'}
                  </button>
                  <button type="button" className="btn btn-secondary btn-sm"
                    onClick={() => setEditingCoverLetter(false)}>Cancel</button>
                </div>
              </form>
            ) : (
              <p className="text-sm" style={{ whiteSpace: 'pre-wrap', marginTop: '0.5rem' }}>
                {application.coverLetter || <span className="text-secondary">No cover letter provided</span>}
              </p>
            )}
          </div>
        </div>

        <div className="card" style={{ marginTop: '1.5rem' }}>
          <div className="card-header">
            <h3 className="card-title">Verification Items</h3>
            {canEdit && <Link to={`/applicant/applications/${id}/verification`} className="btn btn-primary btn-sm">
              + Add Item
            </Link>}
          </div>

          {items.length === 0 ? (
            <div className="empty-state">
              <h3>No verification items yet</h3>
              <p>Add education, experience, or resume documents</p>
              <Link to={`/applicant/applications/${id}/verification`} className="btn btn-primary mt-3">
                Add Verification Item
              </Link>
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Type</th>
                    <th>Submitted Info</th>
                    <th>Document</th>
                    <th>Status</th>
                    <th>HR Note</th>
                    {canEdit && <th>Action</th>}
                  </tr>
                </thead>
                <tbody>
                  {items.map(item => (
                    <tr key={item.id}>
                      {editingItemId === item.id ? (
                        <td colSpan={canEdit ? 6 : 5}>
                          <form onSubmit={saveItem}>
                            <div className="form-group">
                              <label className="form-label">Item Type</label>
                              <select className="form-control" value={itemDraft.itemType}
                                onChange={e => setItemDraft({ ...itemDraft, itemType: e.target.value })}>
                                {['RESUME', 'EDUCATION', 'WORK_EXPERIENCE', 'CERTIFICATION', 'IDENTITY', 'OTHER'].map(type =>
                                  <option key={type} value={type}>{type.replace('_', ' ')}</option>
                                )}
                              </select>
                            </div>
                            <div className="form-group">
                              <label className="form-label">Description / Information</label>
                              <textarea className="form-control" rows={3} value={itemDraft.submittedInfo}
                                onChange={e => setItemDraft({ ...itemDraft, submittedInfo: e.target.value })} />
                            </div>
                            <div className="form-group">
                              <label className="form-label">
                                Replace document{item.documentOriginalName ? ` (current: ${item.documentOriginalName})` : ''}
                              </label>
                              <input className="form-control" type="file" accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
                                onChange={e => setItemFile(e.target.files?.[0] || null)} />
                            </div>
                            <div className="flex gap-2">
                              <button type="submit" className="btn btn-primary btn-sm" disabled={savingItem}>
                                {savingItem ? 'Saving...' : 'Save Changes'}
                              </button>
                              <button type="button" className="btn btn-secondary btn-sm"
                                onClick={() => setEditingItemId(null)}>Cancel</button>
                            </div>
                            {item.status !== 'PENDING' && (
                              <p className="text-sm text-secondary" style={{ marginTop: '0.5rem' }}>
                                Saving changes sends this item back to HR for review.
                              </p>
                            )}
                          </form>
                        </td>
                      ) : (
                        <>
                          <td><span className="badge badge-outline">{item.itemType}</span></td>
                          <td className="text-sm">{item.submittedInfo || '—'}</td>
                          <td className="text-sm">
                            {item.documentOriginalName
                              ? <a href={`/api/documents/download/${item.id}`} className="text-primary" target="_blank" rel="noreferrer">
                                  📎 {item.documentOriginalName}
                                </a>
                              : '—'}
                          </td>
                          <td><StatusBadge status={item.status} /></td>
                          <td className="text-sm text-secondary">{item.hrNote || '—'}</td>
                          {canEdit && <td><button className="btn btn-secondary btn-sm"
                            onClick={() => startEditingItem(item)}>Edit</button></td>}
                        </>
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
      {showDeleteConfirm && (
        <ConfirmDialog
          title="Delete application?"
          description={`Delete your application for ${application.job?.title || 'this job'}? This also removes its verification items and uploaded documents.`}
          confirmLabel="Delete application"
          isBusy={deletingApplication}
          error={deleteError}
          onConfirm={deleteApplication}
          onCancel={() => {
            if (!deletingApplication) {
              setShowDeleteConfirm(false);
              setDeleteError('');
            }
          }}
        />
      )}
    </div>
  );
}
