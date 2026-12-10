package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.ApplicationResponseDto;
import com.jobportal.recruitment.dto.ApplyRequestDto;
import com.jobportal.recruitment.entity.*;
import com.jobportal.recruitment.exception.ResourceNotFoundException;
import com.jobportal.recruitment.repository.ApplicationRepository;
import com.jobportal.recruitment.repository.JobRepository;
import com.jobportal.recruitment.repository.JobSeekerProfileRepository;
import com.jobportal.recruitment.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    
    private final JobRepository jobRepository;
    
    private final UserRepository userRepository;
    
    private final JobSeekerProfileRepository profileRepository;

    public ApplicationService(ApplicationRepository applicationRepository,
                              JobRepository jobRepository,
                              UserRepository userRepository,
                              JobSeekerProfileRepository profileRepository) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public ApplicationResponseDto apply(String email, ApplyRequestDto request) {
        Job job = jobRepository.findById(request.getJobId())
            .filter(Job::isActive)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        JobSeekerProfile profile = profileRepository.findByUserEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Complete your profile before applying"));
        if (profile.getCvFileName() == null) {
            throw new IllegalArgumentException("Upload your CV before applying");
        }
        if (profile.getPhone() == null || profile.getPhone().isBlank()) {
            throw new IllegalArgumentException("Add a phone number to your profile before applying");
        }
        if (applicationRepository.existsByJobIdAndApplicantEmail(job.getId(), email)) {
            throw new IllegalArgumentException("You have already applied to this job");
        }

        User applicant = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Application application = new Application();
        application.setJob(job);
        application.setApplicant(applicant);
        application.setCoverLetter(request.getCoverLetter());
        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> mine(String email) {
        return applicationRepository.findByApplicantEmailOrderByAppliedAtDesc(email)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponseDto> forJob(String employerEmail, Long jobId) {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        ensureOwner(job, employerEmail);

        List<Application> applications = applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
        if (applications.isEmpty()) {
            return List.of();
        }
        List<String> emails = applications.stream().map(a -> a.getApplicant().getEmail()).toList();
        Map<String, String> phones = new HashMap<>();
        for (Object[] row : profileRepository.findPhonesByEmails(emails)) {
            phones.put((String) row[0], (String) row[1]);
        }
        return applications.stream()
            .map(a -> toResponse(a, phones.get(a.getApplicant().getEmail())))
            .toList();
    }

    @Transactional
    public ApplicationResponseDto updateStatus(String employerEmail, Long id, ApplicationStatus status) {
        if (status == ApplicationStatus.APPLIED) {
            throw new IllegalArgumentException("Status can only be set to SHORTLISTED or REJECTED");
        }
        Application application = findOwnedByEmployer(employerEmail, id);
        application.setStatus(status); // dirty checking saves it at commit
        return toResponse(application);
    }

    @Transactional(readOnly = true)
    public String getApplicantEmailForEmployer(String employerEmail, Long id) {
        return findOwnedByEmployer(employerEmail, id).getApplicant().getEmail();
    }

    private Application findOwnedByEmployer(String employerEmail, Long id) {
        Application application = applicationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        ensureOwner(application.getJob(), employerEmail);
        return application;
    }

    private void ensureOwner(Job job, String employerEmail) {
        if (!job.getCompany().getOwner().getEmail().equals(employerEmail)) {
            throw new AccessDeniedException("This job does not belong to your company");
        }
    }

    private ApplicationResponseDto toResponse(Application a) {
        return toResponse(a, null);
    }

    private ApplicationResponseDto toResponse(Application a, String phone) {
        return new ApplicationResponseDto(a.getId(), a.getJob().getId(), a.getJob().getTitle(),
            a.getJob().getCompany().getName(), a.getApplicant().getFullName(),
            a.getApplicant().getEmail(), phone, a.getStatus(), a.getCoverLetter(), a.getAppliedAt());
    }
}