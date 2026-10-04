export interface User {
  userId: number;
  username: string;
  email: string;
  role: 'APPLICANT' | 'HR';
  token: string;
}

export interface ApplicantProfile {
  id: number;
  fullName: string;
  phone: string;
  address: string;
  currentJobTitle: string;
  totalExperience: string;
  skills: string;
  bio: string;
  linkedinUrl: string;
  githubUrl: string;
}

export interface Company {
  id: number;
  name: string;
  industry: string;
  location: string;
  website: string;
  description: string;
  size: string;
}

export interface Job {
  id: number;
  title: string;
  department: string;
  location: string;
  jobType: string;
  salaryRange: string;
  description: string;
  requirements: string;
  requiredDocuments: string;
  deadline: string;
  status: 'OPEN' | 'CLOSED';
  createdAt: string;
  company: Company;
}

export interface Application {
  id: number;
  job: Job;
  applicant: {
    id: number;
    username: string;
    email: string;
    role: string;
    profile?: ApplicantProfile;
  };
  status: 'PENDING' | 'UNDER_REVIEW' | 'VERIFIED' | 'FLAGGED' | 'REJECTED';
  coverLetter: string;
  hrComment: string;
  appliedAt: string;
  updatedAt: string;
}

export interface VerificationItem {
  id: number;
  itemType: string;
  submittedInfo: string;
  documentFileName: string;
  documentOriginalName: string;
  status: 'PENDING' | 'VERIFIED' | 'FLAGGED';
  hrNote: string;
  createdAt: string;
  reviewedAt: string;
}
