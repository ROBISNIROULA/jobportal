package com.jobportal.recruitment.controller;

import com.jobportal.recruitment.dto.CompanyRequestDto;
import com.jobportal.recruitment.dto.CompanyResponseDto;
import com.jobportal.recruitment.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    public ResponseEntity<CompanyResponseDto> create(@Valid @RequestBody CompanyRequestDto request,
                                                     Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(companyService.create(auth.getName(), request));
    }

    @GetMapping("/me")
    public ResponseEntity<CompanyResponseDto> getMine(Authentication auth) {
        return ResponseEntity.ok(companyService.getMine(auth.getName()));
    }
    @PutMapping("/me")
    public CompanyResponseDto update(@Valid @RequestBody CompanyRequestDto request, Authentication auth) {
        return companyService.update(auth.getName(), request);
    }
}