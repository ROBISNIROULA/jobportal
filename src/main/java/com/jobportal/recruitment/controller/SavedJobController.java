package com.jobportal.recruitment.controller;

import com.jobportal.recruitment.dto.JobResponseDto;
import com.jobportal.recruitment.service.SavedJobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/saved-jobs")
public class SavedJobController {

    private final SavedJobService savedJobService;

    public SavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }

    @GetMapping
    public List<JobResponseDto> list(Authentication auth) {
        return savedJobService.list(auth.getName());
    }

    @PostMapping("/{jobId}")
    public ResponseEntity<JobResponseDto> save(@PathVariable Long jobId, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(savedJobService.save(auth.getName(), jobId));
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> remove(@PathVariable Long jobId, Authentication auth) {
        savedJobService.remove(auth.getName(), jobId);
        return ResponseEntity.noContent().build();
    }
}