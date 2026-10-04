package com.jobverify.repository;

import com.jobverify.entity.VerificationItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface VerificationItemRepository extends MongoRepository<VerificationItem, Long> {
    List<VerificationItem> findByApplicationOrderByCreatedAtAsc(com.jobverify.entity.Application application);
    long deleteByApplication(com.jobverify.entity.Application application);
}
