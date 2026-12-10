package com.jobportal.recruitment.dto;

import com.jobportal.recruitment.entity.ApplicationStatus;
import java.time.LocalDateTime;

public class ApplicationResponseDto {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String applicantName;
    private String applicantEmail;
    private String applicantPhone;
    private ApplicationStatus status;
    private String coverLetter;
    private LocalDateTime appliedAt;

    public ApplicationResponseDto(Long id, Long jobId, String jobTitle, String companyName,
                                  String applicantName, String applicantEmail, String applicantPhone,
                                  ApplicationStatus status, String coverLetter, LocalDateTime appliedAt) {
        this.id = id; this.jobId = jobId; this.jobTitle = jobTitle; this.companyName = companyName;
        this.applicantName = applicantName; this.applicantEmail = applicantEmail;
        this.applicantPhone = applicantPhone; this.status = status;
        this.coverLetter = coverLetter; this.appliedAt = appliedAt;
    }

    public Long getId() { return id; }
    public Long getJobId() { return jobId; }
    public String getJobTitle() { return jobTitle; }
    public String getCompanyName() { return companyName; }
    public String getApplicantName() { return applicantName; }
    public String getApplicantEmail() { return applicantEmail; }
    public String getApplicantPhone() { return applicantPhone; }
    public ApplicationStatus getStatus() { return status; }
    public String getCoverLetter() { return coverLetter; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
}