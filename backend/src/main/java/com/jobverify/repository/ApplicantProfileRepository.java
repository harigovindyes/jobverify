package com.jobverify.repository;

import com.jobverify.entity.ApplicantProfile;
import com.jobverify.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface ApplicantProfileRepository extends MongoRepository<ApplicantProfile, Long> {
    Optional<ApplicantProfile> findByUser(User user);
}
