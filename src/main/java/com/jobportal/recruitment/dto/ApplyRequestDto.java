package com.jobportal.recruitment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ApplyRequestDto {
	
    @NotNull(message = "Job id is required")
    private Long jobId;
    
    @Size(max = 2000)
    private String coverLetter;
    
	public Long getJobId() {
		return jobId;
	}
	
	public String getCoverLetter() {
		return coverLetter;
	}
	public void setJobId(Long jobId) {
		this.jobId = jobId;
	}
	public void setCoverLetter(String coverLetter) {
		this.coverLetter = coverLetter;
	}
    
}