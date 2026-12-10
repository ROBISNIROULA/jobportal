package com.jobportal.recruitment.dto;

import jakarta.validation.constraints.NotBlank;

public class CompanyRequestDto {
	
	@NotBlank(message = "Comapny name is required")
	private String name;
	
	private String description;
	
	private String location;
	
	private String website;

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getLocation() {
		return location;
	}

	public String getWebsite() {
		return website;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public void setWebsite(String website) {
		this.website = website;
	}

}
