package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.AdminCompanyDto;
import com.jobportal.recruitment.dto.AdminUserDto;
import com.jobportal.recruitment.dto.JobResponseDto;
import com.jobportal.recruitment.dto.StatsDto;
import com.jobportal.recruitment.entity.ApplicationStatus;
import com.jobportal.recruitment.entity.Company;
import com.jobportal.recruitment.entity.Role;
import com.jobportal.recruitment.entity.User;
import com.jobportal.recruitment.exception.ResourceNotFoundException;
import com.jobportal.recruitment.repository.ApplicationRepository;
import com.jobportal.recruitment.repository.CompanyRepository;
import com.jobportal.recruitment.repository.JobRepository;
import com.jobportal.recruitment.repository.SavedJobRepository;
import com.jobportal.recruitment.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;

    public AdminService(UserRepository userRepository, CompanyRepository companyRepository,
                        JobRepository jobRepository, ApplicationRepository applicationRepository,
                        SavedJobRepository savedJobRepository) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.savedJobRepository = savedJobRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminUserDto> users() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public AdminUserDto setEnabled(Long id, boolean enabled) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin accounts cannot be disabled");
        }
        user.setEnabled(enabled); // dirty checking saves it at commit
        return toDto(user);
    }

    @Transactional(readOnly = true)
    public List<AdminCompanyDto> companies() {
        return companyRepository.findAllByOrderByNameAsc().stream()
            .map(c -> new AdminCompanyDto(c.getId(), c.getName(), c.getLocation(), c.getOwner().getEmail()))
            .toList();
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        // children first, parent last: applications -> saved jobs -> jobs -> company
        applicationRepository.deleteByCompanyId(id);
        savedJobRepository.deleteByCompanyId(id);
        jobRepository.deleteByCompanyId(id);
        companyRepository.delete(company);
    }

    @Transactional(readOnly = true)
    public List<JobResponseDto> jobs() {
        return jobRepository.findAllByOrderByCreatedAtDesc().stream()
            .map(j -> new JobResponseDto(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(),
                j.getJobType(), j.getSalary(), j.getCompany().getName(), j.getCreatedAt()))
            .toList();
    }

    @Transactional
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job not found");
        }
        applicationRepository.deleteByJobId(id);
        savedJobRepository.deleteByJobId(id);
        jobRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            byStatus.put(s.name(), 0L); // statuses with zero applications still show up
        }
        for (Object[] row : applicationRepository.countGroupedByStatus()) {
            byStatus.put(((ApplicationStatus) row[0]).name(), (Long) row[1]);
        }
        return new StatsDto(
            userRepository.count(),
            userRepository.countByRole(Role.JOB_SEEKER),
            userRepository.countByRole(Role.EMPLOYER),
            companyRepository.count(),
            jobRepository.count(),
            applicationRepository.count(),
            byStatus);
    }

    private AdminUserDto toDto(User u) {
        return new AdminUserDto(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isEnabled());
    }
}