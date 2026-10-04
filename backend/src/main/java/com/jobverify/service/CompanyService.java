package com.jobverify.service;

import com.jobverify.entity.Company;
import com.jobverify.entity.User;
import com.jobverify.config.MongoIdGenerator;
import com.jobverify.exception.BadRequestException;
import com.jobverify.exception.ResourceNotFoundException;
import com.jobverify.repository.CompanyRepository;
import com.jobverify.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final MongoIdGenerator mongoIdGenerator;

    public CompanyService(CompanyRepository companyRepository, UserRepository userRepository,
                          MongoIdGenerator mongoIdGenerator) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.mongoIdGenerator = mongoIdGenerator;
    }

    public Company getOrCreateCompany(String username) {
        User user = getUser(username);
        return companyRepository.findByUser(user)
                .orElseGet(() -> {
                    Company c = new Company();
                    c.setUser(user);
                    c.setName("My Company");
                    return companyRepository.save(mongoIdGenerator.assignId(c));
                });
    }

    public Company updateCompany(String username, Map<String, String> data) {
        String name = data.get("name");
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Company name is required");
        }

        User user = getUser(username);
        Company company = companyRepository.findByUser(user)
                .orElseGet(() -> {
                    Company c = new Company();
                    c.setUser(user);
                    return c;
                });

        company.setName(name.trim());
        if (data.containsKey("industry")) company.setIndustry(data.get("industry"));
        if (data.containsKey("location")) company.setLocation(data.get("location"));
        if (data.containsKey("website")) company.setWebsite(data.get("website"));
        if (data.containsKey("description")) company.setDescription(data.get("description"));
        if (data.containsKey("size")) company.setSize(data.get("size"));

        return companyRepository.save(mongoIdGenerator.assignId(company));
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
