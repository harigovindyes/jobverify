package com.jobverify.controller;

import com.jobverify.entity.Application;
import com.jobverify.entity.VerificationItem;
import com.jobverify.service.ApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Applicant: apply for a job
    @PostMapping
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<Application> apply(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> data) {
        Long jobId = Long.parseLong(data.get("jobId"));
        String coverLetter = data.get("coverLetter");
        return ResponseEntity.ok(applicationService.applyForJob(userDetails.getUsername(), jobId, coverLetter));
    }

    // Applicant: view own applications
    @GetMapping("/my")
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<List<Application>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(applicationService.getMyApplications(userDetails.getUsername()));
    }

    // Applicant: edit the cover letter for their application
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<Application> updateApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> data) {
        return ResponseEntity.ok(applicationService.updateApplication(
                userDetails.getUsername(), id, data.get("coverLetter")));
    }

    // Applicant: withdraw and delete their application
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        applicationService.deleteApplication(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    // View specific application (applicant or HR)
    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(applicationService.getApplicationById(id, userDetails.getUsername()));
    }

    // HR: view applications for their company
    @GetMapping("/hr")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<List<Application>> getHrApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(applicationService.getApplicationsForHr(userDetails.getUsername()));
    }

    // HR: review application (approve/reject/flag)
    @PutMapping("/{id}/review")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Application> reviewApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> data) {
        return ResponseEntity.ok(applicationService.reviewApplication(
                userDetails.getUsername(), id, data.get("status"), data.get("comment")));
    }

    // Applicant: submit a verification item (with optional file)
    @PostMapping("/{applicationId}/verification")
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<VerificationItem> submitVerification(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("itemType") String itemType,
            @RequestParam(value = "submittedInfo", required = false) String submittedInfo,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {
        return ResponseEntity.ok(applicationService.submitVerificationItem(
                userDetails.getUsername(), applicationId, itemType, submittedInfo, file));
    }

    // Applicant: correct a previously submitted verification item
    @PutMapping(value = "/verification/{itemId}", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('APPLICANT')")
    public ResponseEntity<VerificationItem> updateVerification(
            @PathVariable Long itemId,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("itemType") String itemType,
            @RequestParam(value = "submittedInfo", required = false) String submittedInfo,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {
        return ResponseEntity.ok(applicationService.updateVerificationItem(
                userDetails.getUsername(), itemId, itemType, submittedInfo, file));
    }

    // Get verification items for an application
    @GetMapping("/{applicationId}/verification")
    public ResponseEntity<List<VerificationItem>> getVerificationItems(
            @PathVariable Long applicationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        // Let service handle access check via getApplicationById
        applicationService.getApplicationById(applicationId, userDetails.getUsername());
        return ResponseEntity.ok(applicationService.getVerificationItems(applicationId));
    }

    // HR: review a verification item
    @PutMapping("/verification/{itemId}/review")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<VerificationItem> reviewVerificationItem(
            @PathVariable Long itemId,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> data) {
        return ResponseEntity.ok(applicationService.reviewVerificationItem(
                userDetails.getUsername(), itemId, data.get("status"), data.get("note")));
    }
}
