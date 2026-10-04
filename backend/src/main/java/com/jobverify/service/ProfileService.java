package com.jobverify.service;

import com.jobverify.entity.ApplicantProfile;
import com.jobverify.entity.User;
import com.jobverify.config.MongoIdGenerator;
import com.jobverify.exception.ResourceNotFoundException;
import com.jobverify.repository.ApplicantProfileRepository;
import com.jobverify.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ProfileService {

    private final ApplicantProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final MongoIdGenerator mongoIdGenerator;

    public ProfileService(ApplicantProfileRepository profileRepository, UserRepository userRepository,
                          MongoIdGenerator mongoIdGenerator) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.mongoIdGenerator = mongoIdGenerator;
    }

    public ApplicantProfile getOrCreateProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return profileRepository.findByUser(user)
                .orElseGet(() -> {
                    ApplicantProfile profile = new ApplicantProfile(user);
                    return profileRepository.save(mongoIdGenerator.assignId(profile));
                });
    }

    public ApplicantProfile updateProfile(String username, Map<String, String> data) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ApplicantProfile profile = profileRepository.findByUser(user)
                .orElseGet(() -> new ApplicantProfile(user));

        if (data.containsKey("fullName")) profile.setFullName(data.get("fullName"));
        if (data.containsKey("phone")) profile.setPhone(data.get("phone"));
        if (data.containsKey("address")) profile.setAddress(data.get("address"));
        if (data.containsKey("currentJobTitle")) profile.setCurrentJobTitle(data.get("currentJobTitle"));
        if (data.containsKey("totalExperience")) profile.setTotalExperience(data.get("totalExperience"));
        if (data.containsKey("skills")) profile.setSkills(data.get("skills"));
        if (data.containsKey("bio")) profile.setBio(data.get("bio"));
        if (data.containsKey("linkedinUrl")) profile.setLinkedinUrl(data.get("linkedinUrl"));
        if (data.containsKey("githubUrl")) profile.setGithubUrl(data.get("githubUrl"));

        return profileRepository.save(mongoIdGenerator.assignId(profile));
    }

    public ApplicantProfile getProfileByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return profileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user " + userId));
    }
}
