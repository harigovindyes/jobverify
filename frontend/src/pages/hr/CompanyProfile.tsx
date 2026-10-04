import React, { useEffect, useState } from 'react';
import api from '../../api/axios';
import { Company } from '../../types';

type CompanyForm = Omit<Company, 'id'>;

const emptyCompany: CompanyForm = {
  name: '',
  industry: '',
  location: '',
  website: '',
  description: '',
  size: ''
};

export default function CompanyProfile() {
  const [form, setForm] = useState<CompanyForm>(emptyCompany);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    api.get<Company>('/company')
      .then(({ data }) => setForm({
        name: data.name || '',
        industry: data.industry || '',
        location: data.location || '',
        website: data.website || '',
        description: data.description || '',
        size: data.size || ''
      }))
      .catch((err) => setError(err.response?.data?.message || 'Unable to load company profile'))
      .finally(() => setLoading(false));
  }, []);

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const { data } = await api.put<Company>('/company', form);
      setForm({
        name: data.name || '',
        industry: data.industry || '',
        location: data.location || '',
        website: data.website || '',
        description: data.description || '',
        size: data.size || ''
      });
      setSuccess('Company profile saved. You can now post jobs.');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Unable to save company profile');
    } finally {
      setSaving(false);
    }
  };

  const field = (key: keyof CompanyForm) => ({
    value: form[key],
    onChange: (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
      setForm(current => ({ ...current, [key]: event.target.value }));
      setSuccess('');
    }
  });

  if (loading) return <div className="loading">Loading company profile...</div>;

  return (
    <div className="page">
      <div className="container">
        <div className="page-header">
          <h1>Company Profile</h1>
          <p>Set up your company details before posting jobs.</p>
        </div>

        {error && <div className="alert alert-error" role="alert">{error}</div>}
        {success && <div className="alert alert-success" role="status">{success}</div>}

        <div className="card">
          <form onSubmit={handleSubmit}>
            <div className="grid-2">
              <div className="form-group">
                <label className="form-label" htmlFor="company-name">Company name *</label>
                <input id="company-name" className="form-control" required maxLength={100}
                  placeholder="e.g. Acme Technologies" {...field('name')} />
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="company-industry">Industry</label>
                <input id="company-industry" className="form-control" placeholder="e.g. Information Technology"
                  {...field('industry')} />
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="company-location">Location</label>
                <input id="company-location" className="form-control" placeholder="City, Country"
                  {...field('location')} />
              </div>
              <div className="form-group">
                <label className="form-label" htmlFor="company-size">Company size</label>
                <input id="company-size" className="form-control" placeholder="e.g. 50-200 employees"
                  {...field('size')} />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label" htmlFor="company-website">Website</label>
              <input id="company-website" className="form-control" type="url"
                placeholder="https://example.com" {...field('website')} />
            </div>
            <div className="form-group">
              <label className="form-label" htmlFor="company-description">Company description</label>
              <textarea id="company-description" className="form-control" rows={5}
                placeholder="Tell applicants about your company..." {...field('description')} />
            </div>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Company Profile'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
