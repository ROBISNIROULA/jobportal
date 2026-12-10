package com.jobportal.recruitment.controller;

import com.jobportal.recruitment.dto.*;
import com.jobportal.recruitment.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<AdminUserDto> users() {
        return adminService.users();
    }

    @PatchMapping("/users/{id}/enabled")
    public AdminUserDto setEnabled(@PathVariable Long id, @Valid @RequestBody EnabledRequestDto request) {
        return adminService.setEnabled(id, request.enabled());
    }

    @GetMapping("/companies")
    public List<AdminCompanyDto> companies() {
        return adminService.companies();
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        adminService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/jobs")
    public List<JobResponseDto> jobs() {
        return adminService.jobs();
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        adminService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public StatsDto stats() {
        return adminService.stats();
    }
}