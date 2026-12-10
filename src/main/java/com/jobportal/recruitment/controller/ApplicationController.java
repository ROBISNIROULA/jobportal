package com.jobportal.recruitment.controller;

import com.jobportal.recruitment.dto.ApplicationResponseDto;
import com.jobportal.recruitment.dto.ApplyRequestDto;
import com.jobportal.recruitment.dto.StatusUpdateRequestDto;
import com.jobportal.recruitment.service.ApplicationService;
import com.jobportal.recruitment.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;
    
    private final ProfileService profileService;

    public ApplicationController(ApplicationService applicationService, ProfileService profileService) {
        this.applicationService = applicationService;
        this.profileService = profileService;
    }

    // ----- Job seeker -----
    @PostMapping("/api/applications")
    public ResponseEntity<ApplicationResponseDto> apply(@Valid @RequestBody ApplyRequestDto request,
                                                        Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(applicationService.apply(auth.getName(), request));
    }

    @GetMapping("/api/applications/mine")
    public List<ApplicationResponseDto> mine(Authentication auth) {
        return applicationService.mine(auth.getName());
    }

    // ----- Employer -----
    @GetMapping("/api/jobs/{jobId}/applications")
    public List<ApplicationResponseDto> forJob(@PathVariable Long jobId, Authentication auth) {
        return applicationService.forJob(auth.getName(), jobId);
    }

    @PatchMapping("/api/applications/{id}/status")
    public ApplicationResponseDto updateStatus(@PathVariable Long id,
                                               @Valid @RequestBody StatusUpdateRequestDto request,
                                               Authentication auth) {
        return applicationService.updateStatus(auth.getName(), id, request.getStatus());
    }

    @GetMapping("/api/applications/{id}/cv")
    public ResponseEntity<Resource> downloadApplicantCv(@PathVariable Long id, Authentication auth) {
        String applicantEmail = applicationService.getApplicantEmailForEmployer(auth.getName(), id);
        ProfileService.CvFile cv = profileService.loadCv(applicantEmail);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(cv.originalName()).build().toString())
            .body(cv.resource());
    }
}