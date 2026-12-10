package com.jobportal.recruitment.controller;

import com.jobportal.recruitment.dto.ProfileRequestDto;
import com.jobportal.recruitment.dto.ProfileResponseDto;
import com.jobportal.recruitment.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PutMapping
    public ProfileResponseDto save(@Valid @RequestBody ProfileRequestDto request, Authentication auth) {
        return profileService.save(auth.getName(), request);
    }

    @GetMapping("/me")
    public ProfileResponseDto getMine(Authentication auth) {
        return profileService.getMine(auth.getName());
    }

    @PostMapping(value = "/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfileResponseDto uploadCv(@RequestParam("file") MultipartFile file, Authentication auth)
            throws IOException {
        return profileService.uploadCv(auth.getName(), file);
    }

    @GetMapping("/cv")
    public ResponseEntity<Resource> downloadCv(Authentication auth) {
        ProfileService.CvFile cv = profileService.loadCv(auth.getName());
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(cv.originalName()).build().toString())
            .body(cv.resource());
    }
}