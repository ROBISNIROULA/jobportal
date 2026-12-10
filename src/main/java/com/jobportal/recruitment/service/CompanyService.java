package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.CompanyRequestDto;
import com.jobportal.recruitment.dto.CompanyResponseDto;
import com.jobportal.recruitment.entity.Company;
import com.jobportal.recruitment.entity.User;
import com.jobportal.recruitment.exception.ResourceNotFoundException;
import com.jobportal.recruitment.repository.CompanyRepository;
import com.jobportal.recruitment.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public CompanyService(CompanyRepository companyRepository, UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CompanyResponseDto create(String ownerEmail, CompanyRequestDto request) {
        if (companyRepository.existsByOwnerEmail(ownerEmail)) {
            throw new IllegalArgumentException("Company profile already exists for this employer");
        }
        User owner = userRepository.findByEmail(ownerEmail)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Company company = new Company();
        company.setName(request.getName());
        company.setDescription(request.getDescription());
        company.setLocation(request.getLocation());
        company.setWebsite(request.getWebsite());
        company.setOwner(owner);

        return toResponse(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public CompanyResponseDto getMine(String ownerEmail) {
        Company company = companyRepository.findByOwnerEmail(ownerEmail)
            .orElseThrow(() -> new ResourceNotFoundException("No company profile yet"));
        return toResponse(company);
    }

    private CompanyResponseDto toResponse(Company c) {
        return new CompanyResponseDto(c.getId(), c.getName(), c.getDescription(),
            c.getLocation(), c.getWebsite(), c.getOwner().getEmail());
    }
    @Transactional
    public CompanyResponseDto update(String ownerEmail, CompanyRequestDto request) {
        Company company = companyRepository.findByOwnerEmail(ownerEmail)
            .orElseThrow(() -> new ResourceNotFoundException("No company profile yet"));
        company.setName(request.getName());
        company.setDescription(request.getDescription());
        company.setLocation(request.getLocation());
        company.setWebsite(request.getWebsite());
        return toResponse(company); // dirty checking saves it at commit
    }
    
}