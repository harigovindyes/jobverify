package com.jobverify.controller;

import com.jobverify.entity.ApplicantProfile;
import com.jobverify.service.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<ApplicantProfile> getMyProfile(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(profileService.getOrCreateProfile(userDetails.getUsername()));
    }

    @PutMapping
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<ApplicantProfile> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> data) {
        return ResponseEntity.ok(profileService.updateProfile(userDetails.getUsername(), data));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<ApplicantProfile> getProfileByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getProfileByUserId(userId));
    }
}
