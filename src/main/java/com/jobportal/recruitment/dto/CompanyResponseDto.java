package com.jobportal.recruitment.dto;

public class CompanyResponseDto {
	
	private Long id;
	
	private String name;
	
	private String description;
	
	private String location;
	
	private String website;
	
	private String ownerEmail;
	
	public CompanyResponseDto(Long id, String name, String description, String location, String website, String ownerEmail) {
		this.id=id;
		this.name=name;
		this.description=description;
		this.location=location;
		this.website=website;
		this.ownerEmail=ownerEmail;
	}

	public Long getId() {
		return id;
	}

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

	public String getOwnerEmail() {
		return ownerEmail;
	}
	

}
