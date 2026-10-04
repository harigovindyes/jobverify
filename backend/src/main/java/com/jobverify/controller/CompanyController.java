package com.jobverify.controller;

import com.jobverify.entity.Company;
import com.jobverify.service.CompanyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Company> getMyCompany(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(companyService.getOrCreateCompany(userDetails.getUsername()));
    }

    @PutMapping
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<Company> updateCompany(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> data) {
        return ResponseEntity.ok(companyService.updateCompany(userDetails.getUsername(), data));
    }
}
