package com.jobverify.repository;

import com.jobverify.entity.Application;
import com.jobverify.entity.Job;
import com.jobverify.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends MongoRepository<Application, Long> {
    List<Application> findByApplicantOrderByAppliedAtDesc(User applicant);
    Optional<Application> findByJobAndApplicant(Job job, User applicant);
    boolean existsByJobAndApplicant(Job job, User applicant);
    List<Application> findByJobOrderByAppliedAtDesc(Job job);
}
