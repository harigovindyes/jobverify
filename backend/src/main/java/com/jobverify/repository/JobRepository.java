package com.jobverify.repository;

import com.jobverify.entity.Job;
import com.jobverify.entity.Job.JobStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface JobRepository extends MongoRepository<Job, Long> {
    List<Job> findByStatus(JobStatus status);
    List<Job> findByCompanyOrderByCreatedAtDesc(com.jobverify.entity.Company company);
}
