package com.jobportal.recruitment.controller;

import com.jobportal.recruitment.dto.JobRequestDto;
import com.jobportal.recruitment.dto.JobResponseDto;
import com.jobportal.recruitment.entity.JobType;
import com.jobportal.recruitment.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public List<JobResponseDto> search(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String location,
                                       @RequestParam(required = false) JobType type) {
        return jobService.search(keyword, location, type);
    }

    @GetMapping("/mine")
    public List<JobResponseDto> mine(Authentication auth) {
        return jobService.mine(auth.getName());
    }

    @GetMapping("/{id}")
    public JobResponseDto get(@PathVariable Long id) {
        return jobService.get(id);
    }

    @PostMapping
    public ResponseEntity<JobResponseDto> create(@Valid @RequestBody JobRequestDto request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(auth.getName(), request));
    }

    @PutMapping("/{id}")
    public JobResponseDto update(@PathVariable Long id, @Valid @RequestBody JobRequestDto request,
                                 Authentication auth) {
        return jobService.update(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        jobService.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}