package com.jobportal.recruitment.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "applicant_id"}))
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(length = 2000)
    private String coverLetter;

    private LocalDateTime appliedAt;

    @PrePersist
    void onCreate() {
        appliedAt = LocalDateTime.now();
    }

	public Long getId() {
		return id;
	}

	public Job getJob() {
		return job;
	}

	public User getApplicant() {
		return applicant;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public String getCoverLetter() {
		return coverLetter;
	}

	public LocalDateTime getAppliedAt() {
		return appliedAt;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setJob(Job job) {
		this.job = job;
	}

	public void setApplicant(User applicant) {
		this.applicant = applicant;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

	public void setCoverLetter(String coverLetter) {
		this.coverLetter = coverLetter;
	}

	public void setAppliedAt(LocalDateTime appliedAt) {
		this.appliedAt = appliedAt;
	}

    
}