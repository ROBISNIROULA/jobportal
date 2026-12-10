package com.jobportal.recruitment.dto;

import com.jobportal.recruitment.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequestDto {
	
    @NotNull(message = "Status is required")
    private ApplicationStatus status;

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

    
}