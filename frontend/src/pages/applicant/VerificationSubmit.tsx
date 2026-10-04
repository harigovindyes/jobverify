import React, { useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import api from '../../api/axios';

const ITEM_TYPES = ['RESUME', 'EDUCATION', 'WORK_EXPERIENCE', 'CERTIFICATION', 'IDENTITY', 'OTHER'];

export default function VerificationSubmit() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [itemType, setItemType] = useState('RESUME');
  const [submittedInfo, setSubmittedInfo] = useState('');
  const [file, setFile] = useState<File | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!submittedInfo.trim() && !file) {
      setError('Please provide either a description or a document file.');
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      const formData = new FormData();
      formData.append('itemType', itemType);
      if (submittedInfo) formData.append('submittedInfo', submittedInfo);
      if (file) formData.append('file', file);

      await api.post(`/applications/${id}/verification`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      setSuccess('Verification item submitted successfully!');
      setSubmittedInfo('');
      setFile(null);
      setItemType('RESUME');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Submission failed');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page">
      <div className="container">
        <div style={{ marginBottom: '1rem' }}>
          <Link to={`/applicant/applications/${id}`} className="text-sm text-secondary">← Back to Application</Link>
        </div>

        <div className="page-header">
          <h1>Submit Verification</h1>
          <p>Add supporting documents and information for your application</p>
        </div>

        {success && (
          <div className="alert alert-success">
            {success} &nbsp;
            <button className="btn btn-primary btn-sm" onClick={() => navigate(`/applicant/applications/${id}`)}>
              View Application
            </button>
          </div>
        )}
        {error && <div className="alert alert-error">{error}</div>}

        <div className="card">
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Item Type</label>
              <select id="item-type" className="form-control" value={itemType}
                onChange={e => setItemType(e.target.value)}>
                {ITEM_TYPES.map(t => (
                  <option key={t} value={t}>{t.replace('_', ' ')}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Description / Information</label>
              <textarea id="submitted-info" className="form-control" rows={5}
                placeholder={
                  itemType === 'EDUCATION' ? 'e.g. B.Tech CSE from IIT Delhi, 2022, CGPA 8.5' :
                  itemType === 'WORK_EXPERIENCE' ? 'e.g. Software Engineer at Infosys, Jan 2021 - Dec 2023' :
                  itemType === 'CERTIFICATION' ? 'e.g. AWS Certified Developer, 2023, Credential ID: XYZ123' :
                  'Describe this verification item...'
                }
                value={submittedInfo}
                onChange={e => setSubmittedInfo(e.target.value)}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Upload Document (optional)</label>
              <div style={{ border: '2px dashed var(--border)', borderRadius: 'var(--radius-md)', padding: '1.5rem', textAlign: 'center', cursor: 'pointer', background: 'var(--surface-alt)' }}
                onClick={() => document.getElementById('file-input')?.click()}>
                {file ? (
                  <div>
                    <span className="text-primary font-medium">📎 {file.name}</span>
                    <div className="text-sm text-secondary">({(file.size / 1024).toFixed(1)} KB)</div>
                  </div>
                ) : (
                  <div>
                    <div style={{ fontSize: '2rem' }}>📄</div>
                    <div className="text-secondary text-sm">Click to upload PDF, JPG, PNG (max 10 MB)</div>
                  </div>
                )}
              </div>
              <input id="file-input" type="file" style={{ display: 'none' }}
                accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
                onChange={e => setFile(e.target.files?.[0] || null)} />
              {file && (
                <button type="button" className="btn btn-secondary btn-sm" style={{ marginTop: '0.5rem' }}
                  onClick={() => setFile(null)}>Remove file</button>
              )}
            </div>

            <div className="flex gap-2">
              <button type="submit" id="submit-verification" className="btn btn-primary" disabled={submitting}>
                {submitting ? 'Submitting...' : 'Submit Verification Item'}
              </button>
              <Link to={`/applicant/applications/${id}`} className="btn btn-secondary">Cancel</Link>
            </div>
          </form>
        </div>

        <div className="card" style={{ marginTop: '1.5rem' }}>
          <h3 className="card-title">Tips for Verification</h3>
          <ul style={{ paddingLeft: '1.25rem', marginTop: '0.5rem' }}>
            <li className="text-sm text-secondary mb-2">Upload clear, legible scans or photos of your documents</li>
            <li className="text-sm text-secondary mb-2">Include degree certificates, experience letters, or offer letters</li>
            <li className="text-sm text-secondary mb-2">Ensure document dates and names match your profile information</li>
            <li className="text-sm text-secondary">You can submit multiple items — one per document or credential</li>
          </ul>
        </div>
      </div>
    </div>
  );
}
