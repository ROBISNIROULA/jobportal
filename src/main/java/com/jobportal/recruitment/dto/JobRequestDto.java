package com.jobportal.recruitment.dto;

import com.jobportal.recruitment.entity.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class JobRequestDto {
	
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    private String location;
    
    @NotNull(message = "Job type is required")
    private JobType jobType;
    
    private Integer salary;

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

	public void setTitle(String title) {
		this.title = title;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public void setJobType(JobType jobType) {
		this.jobType = jobType;
	}

	public void setSalary(Integer salary) {
		this.salary = salary;
	}
    
}