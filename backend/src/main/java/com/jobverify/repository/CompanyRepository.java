package com.jobverify.repository;

import com.jobverify.entity.Company;
import com.jobverify.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface CompanyRepository extends MongoRepository<Company, Long> {
    Optional<Company> findByUser(User user);
}
