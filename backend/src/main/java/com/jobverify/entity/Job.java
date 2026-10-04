package com.jobverify.entity;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "jobs")
public class Job implements LongIdDocument {

    @Id
    private Long id;

    @DocumentReference
    private Company company;

    private String title;

    private String department;

    private String location;
    private String jobType;
    private String salaryRange;

    private String description;

    private String requirements;

    private String requiredDocuments;

    private LocalDate deadline;

    private JobStatus status;

    @CreatedDate
    private LocalDateTime createdAt;

    public enum JobStatus {
        OPEN, CLOSED
    }

    // Constructors
    public Job() {}

    @Override
    public void initializeForInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = JobStatus.OPEN;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public String getSalaryRange() { return salaryRange; }
    public void setSalaryRange(String salaryRange) { this.salaryRange = salaryRange; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public String getRequiredDocuments() { return requiredDocuments; }
    public void setRequiredDocuments(String requiredDocuments) { this.requiredDocuments = requiredDocuments; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
