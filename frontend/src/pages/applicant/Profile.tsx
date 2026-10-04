import React, { useEffect, useState } from 'react';
import api from '../../api/axios';
import { ApplicantProfile as ProfileType } from '../../types';

export default function Profile() {
  const [profile, setProfile] = useState<ProfileType | null>(null);
  const [form, setForm] = useState<any>({});
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/profile').then(r => {
      setProfile(r.data);
      setForm(r.data);
    }).catch(console.error).finally(() => setLoading(false));
  }, []);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      const res = await api.put('/profile', form);
      setProfile(res.data);
      setSuccess('Profile updated successfully!');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to save profile');
    } finally {
      setSaving(false);
    }
  };

  const field = (key: string) => ({
    value: form[key] || '',
    onChange: (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
      setForm({ ...form, [key]: e.target.value })
  });

  if (loading) return <div className="loading">Loading profile...</div>;

  return (
    <div className="page">
      <div className="container">
        <div className="page-header">
          <h1>My Profile</h1>
          <p>Keep your profile up to date for better verification results</p>
        </div>

        {success && <div className="alert alert-success">{success}</div>}
        {error && <div className="alert alert-error">{error}</div>}

        <div className="card">
          <form onSubmit={handleSave}>
            <h3 className="section-title">Personal Information</h3>
            <div className="grid-2">
              <div className="form-group">
                <label className="form-label">Full Name</label>
                <input id="fullName" className="form-control" type="text" placeholder="Your full name" {...field('fullName')} />
              </div>
              <div className="form-group">
                <label className="form-label">Phone Number</label>
                <input id="phone" className="form-control" type="text" placeholder="+91-XXXXXXXXXX" {...field('phone')} />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Address</label>
              <input id="address" className="form-control" type="text" placeholder="City, State" {...field('address')} />
            </div>

            <h3 className="section-title" style={{ marginTop: '1.5rem' }}>Professional Information</h3>
            <div className="grid-2">
              <div className="form-group">
                <label className="form-label">Current Job Title</label>
                <input id="currentJobTitle" className="form-control" type="text" placeholder="e.g. Software Engineer" {...field('currentJobTitle')} />
              </div>
              <div className="form-group">
                <label className="form-label">Total Experience</label>
                <input id="totalExperience" className="form-control" type="text" placeholder="e.g. 2 years" {...field('totalExperience')} />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Skills</label>
              <input id="skills" className="form-control" type="text" placeholder="Java, Spring Boot, MongoDB, REST APIs..." {...field('skills')} />
            </div>
            <div className="form-group">
              <label className="form-label">Professional Bio</label>
              <textarea id="bio" className="form-control" rows={4} placeholder="Brief professional summary..." {...field('bio')} />
            </div>

            <h3 className="section-title" style={{ marginTop: '1.5rem' }}>Online Profiles (Optional)</h3>
            <div className="grid-2">
              <div className="form-group">
                <label className="form-label">LinkedIn URL</label>
                <input id="linkedinUrl" className="form-control" type="url" placeholder="https://linkedin.com/in/..." {...field('linkedinUrl')} />
              </div>
              <div className="form-group">
                <label className="form-label">GitHub URL</label>
                <input id="githubUrl" className="form-control" type="url" placeholder="https://github.com/..." {...field('githubUrl')} />
              </div>
            </div>

            <button type="submit" id="save-profile" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : 'Save Profile'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
