package com.jobportal.recruitment.service;

import com.jobportal.recruitment.dto.JobResponseDto;
import com.jobportal.recruitment.entity.Job;
import com.jobportal.recruitment.entity.SavedJob;
import com.jobportal.recruitment.entity.User;
import com.jobportal.recruitment.exception.ResourceNotFoundException;
import com.jobportal.recruitment.repository.JobRepository;
import com.jobportal.recruitment.repository.SavedJobRepository;
import com.jobportal.recruitment.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public SavedJobService(SavedJobRepository savedJobRepository,
                           JobRepository jobRepository,
                           UserRepository userRepository) {
        this.savedJobRepository = savedJobRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public JobResponseDto save(String email, Long jobId) {
        Job job = jobRepository.findById(jobId)
            .filter(Job::isActive)
            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (savedJobRepository.existsByUserEmailAndJobId(email, jobId)) {
            throw new IllegalArgumentException("Job already saved");
        }
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SavedJob saved = new SavedJob();
        saved.setUser(user);
        saved.setJob(job);
        savedJobRepository.save(saved);
        return toResponse(job);
    }

    @Transactional
    public void remove(String email, Long jobId) {
        SavedJob saved = savedJobRepository.findByUserEmailAndJobId(email, jobId)
            .orElseThrow(() -> new ResourceNotFoundException("Job is not in your saved list"));
        savedJobRepository.delete(saved);
    }

    @Transactional(readOnly = true)
    public List<JobResponseDto> list(String email) {
        return savedJobRepository.findByUserEmailOrderBySavedAtDesc(email).stream()
            .map(SavedJob::getJob)
            .filter(Job::isActive)
            .map(this::toResponse)
            .toList();
    }

    private JobResponseDto toResponse(Job j) {
        return new JobResponseDto(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(),
            j.getJobType(), j.getSalary(), j.getCompany().getName(), j.getCreatedAt());
    }
}