package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.JobRequestDto;
import com.jobportal.recruitment.dto.JobResponseDto;
import com.jobportal.recruitment.entity.Company;
import com.jobportal.recruitment.entity.Job;
import com.jobportal.recruitment.entity.JobType;
import com.jobportal.recruitment.exception.ResourceNotFoundException;
import com.jobportal.recruitment.repository.ApplicationRepository;
import com.jobportal.recruitment.repository.CompanyRepository;
import com.jobportal.recruitment.repository.JobRepository;
import com.jobportal.recruitment.repository.SavedJobRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final ApplicationRepository applicationRepository;

    private final JobRepository jobRepository;
    private final SavedJobRepository savedJobRepository;
    private final CompanyRepository companyRepository;

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository, ApplicationRepository applicationRepository, SavedJobRepository savedJobRepository) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.savedJobRepository = savedJobRepository;
        this.applicationRepository = applicationRepository;
        
    }

    @Transactional
    public JobResponseDto create(String email, JobRequestDto request) {
        Company company = companyRepository.findByOwnerEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Create a company profile before posting jobs"));
        Job job = new Job();
        apply(job, request);
        job.setCompany(company);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponseDto update(String email, Long id, JobRequestDto request) {
        Job job = getOwnedJob(email, id);
        apply(job, request);
        return toResponse(job); // no save() needed: Hibernate's dirty checking writes the changes at commit
    }

    @Transactional
    public void delete(String email, Long id) {
        Job job = getOwnedJob(email, id);
        applicationRepository.deleteByJobId(id);
        savedJobRepository.deleteByJobId(id);
        jobRepository.delete(job);
    }

    @Transactional(readOnly = true)
    public JobResponseDto get(Long id) {
        Job job = jobRepository.findById(id)
            .filter(Job::isActive)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        return toResponse(job);
    }

    @Transactional(readOnly = true)
    public List<JobResponseDto> search(String keyword, String location, JobType type) {
        String k = keyword == null ? "" : keyword.trim();
        String l = location == null ? "" : location.trim();
        return jobRepository.search(k, l, type).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponseDto> mine(String email) {
        return jobRepository.findByCompanyOwnerEmailOrderByCreatedAtDesc(email)
            .stream().map(this::toResponse).toList();
    }

    private Job getOwnedJob(String email, Long id) {
        Job job = jobRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!job.getCompany().getOwner().getEmail().equals(email)) {
            throw new AccessDeniedException("You can only modify your own jobs");
        }
        return job;
    }

    private void apply(Job job, JobRequestDto r) {
        job.setTitle(r.getTitle());
        job.setDescription(r.getDescription());
        job.setLocation(r.getLocation());
        job.setJobType(r.getJobType());
        job.setSalary(r.getSalary());
    }

    private JobResponseDto toResponse(Job j) {
        return new JobResponseDto(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(),
            j.getJobType(), j.getSalary(), j.getCompany().getName(), j.getCreatedAt());
    }
}