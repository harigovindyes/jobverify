package com.jobverify.controller;

import com.jobverify.entity.VerificationItem;
import com.jobverify.exception.ResourceNotFoundException;
import com.jobverify.repository.VerificationItemRepository;
import com.jobverify.service.ApplicationService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final ApplicationService applicationService;
    private final VerificationItemRepository verificationItemRepository;

    public DocumentController(ApplicationService applicationService,
                              VerificationItemRepository verificationItemRepository) {
        this.applicationService = applicationService;
        this.verificationItemRepository = verificationItemRepository;
    }

    @GetMapping("/download/{itemId}")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long itemId,
            @AuthenticationPrincipal UserDetails userDetails) throws MalformedURLException {

        VerificationItem item = verificationItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification item not found"));

        if (item.getDocumentFileName() == null) {
            throw new ResourceNotFoundException("No document attached to this item");
        }

        // Access check: applicant or HR can download
        Long appId = item.getApplication().getId();
        applicationService.getApplicationById(appId, userDetails.getUsername());

        Path filePath = applicationService.getDocumentPath(item.getDocumentFileName());
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            throw new ResourceNotFoundException("File not found on server");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + item.getDocumentOriginalName() + "\"")
                .body(resource);
    }
}
