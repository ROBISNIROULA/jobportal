package com.jobportal.recruitment.dto;

import com.jobportal.recruitment.entity.JobType;
import java.time.LocalDateTime;

public class JobResponseDto {
	
    private Long id;
    
    private String title;
    
    private String description;
    
    private String location;
    
    private JobType jobType;
    
    private Integer salary;
    
    private String companyName;
    
    private LocalDateTime createdAt;

    public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getLocation() {
		return location;
	}

	public JobType getJobType() {
		return jobType;
	}

	public Integer getSalary() {
		return salary;
	}

	public String getCompanyName() {
		return companyName;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public JobResponseDto(Long id, String title, String description, String location,
                          JobType jobType, Integer salary, String companyName, LocalDateTime createdAt) {
        this.id = id; this.title = title; this.description = description;
        this.location = location; this.jobType = jobType; this.salary = salary;
        this.companyName = companyName; this.createdAt = createdAt;
    }


}