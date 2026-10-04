package com.jobverify.service;

import com.jobverify.entity.Company;
import com.jobverify.entity.Job;
import com.jobverify.entity.User;
import com.jobverify.config.MongoIdGenerator;
import com.jobverify.exception.BadRequestException;
import com.jobverify.exception.ForbiddenException;
import com.jobverify.exception.ResourceNotFoundException;
import com.jobverify.repository.CompanyRepository;
import com.jobverify.repository.ApplicationRepository;
import com.jobverify.repository.JobRepository;
import com.jobverify.repository.UserRepository;
import com.jobverify.repository.VerificationItemRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final VerificationItemRepository verificationItemRepository;
    private final MongoIdGenerator mongoIdGenerator;
    private String uploadDir = "uploads";

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository,
                      UserRepository userRepository, ApplicationRepository applicationRepository,
                      VerificationItemRepository verificationItemRepository,
                      MongoIdGenerator mongoIdGenerator) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.verificationItemRepository = verificationItemRepository;
        this.mongoIdGenerator = mongoIdGenerator;
    }

    public List<Job> getAllOpenJobs() {
        return jobRepository.findByStatus(Job.JobStatus.OPEN);
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    public List<Job> getJobsByHrUser(String username) {
        Company company = getCompanyByUsername(username);
        return jobRepository.findByCompanyOrderByCreatedAtDesc(company);
    }

    public Job createJob(String username, Map<String, String> data) {
        Company company = getCompanyByUsername(username);

        Job job = new Job();
        job.setCompany(company);
        job.setStatus(Job.JobStatus.OPEN);
        setJobFields(job, data);
        return jobRepository.save(mongoIdGenerator.assignId(job));
    }

    public Job updateJob(String username, Long jobId, Map<String, String> data) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        Company company = getCompanyByUsername(username);
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new ForbiddenException("You can only edit your own company's jobs");
        }

        setJobFields(job, data);
        return jobRepository.save(mongoIdGenerator.assignId(job));
    }

    public void deleteJob(String username, Long jobId) throws IOException {
        Company company = getCompanyByUsername(username);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!job.getCompany().getId().equals(company.getId())) {
            throw new ForbiddenException("You can only delete your own company's jobs");
        }

        Path uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
        for (var application : applicationRepository.findByJobOrderByAppliedAtDesc(job)) {
            Path applicationUploadDir = uploadRoot.resolve(String.valueOf(application.getId())).normalize();
            if (!applicationUploadDir.startsWith(uploadRoot)) {
                throw new IOException("Invalid application upload directory");
            }
            if (Files.exists(applicationUploadDir)) {
                try (var paths = Files.walk(applicationUploadDir)) {
                    for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                        Files.delete(path);
                    }
                }
            }
            verificationItemRepository.deleteByApplication(application);
            applicationRepository.delete(application);
        }
        jobRepository.delete(job);
    }

    private void setJobFields(Job job, Map<String, String> data) {
        if (data.containsKey("title")) {
            if (data.get("title") == null || data.get("title").isBlank())
                throw new BadRequestException("Job title is required");
            job.setTitle(data.get("title"));
        }
        if (data.containsKey("department")) job.setDepartment(data.get("department"));
        if (data.containsKey("location")) job.setLocation(data.get("location"));
        if (data.containsKey("jobType")) job.setJobType(data.get("jobType"));
        if (data.containsKey("salaryRange")) job.setSalaryRange(data.get("salaryRange"));
        if (data.containsKey("description")) job.setDescription(data.get("description"));
        if (data.containsKey("requirements")) job.setRequirements(data.get("requirements"));
        if (data.containsKey("requiredDocuments")) job.setRequiredDocuments(data.get("requiredDocuments"));
        if (data.containsKey("deadline") && data.get("deadline") != null && !data.get("deadline").isBlank()) {
            job.setDeadline(LocalDate.parse(data.get("deadline")));
        }
        if (data.containsKey("status")) {
            try {
                job.setStatus(Job.JobStatus.valueOf(data.get("status").toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid job status");
            }
        }
    }

    private Company getCompanyByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return companyRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Please create a company profile first"));
    }
}
