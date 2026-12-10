package com.jobportal.recruitment.dto;

import jakarta.validation.constraints.Size;

public class ProfileRequestDto {
    @Size(max = 20)
    private String phone;
    @Size(max = 150)
    private String headline;
    @Size(max = 2000)
    private String summary;
    @Size(max = 1000)
    private String skills;
	public String getPhone() {
		return phone;
	}
	public String getHeadline() {
		return headline;
	}
	public String getSummary() {
		return summary;
	}
	public String getSkills() {
		return skills;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public void setHeadline(String headline) {
		this.headline = headline;
	}
	public void setSummary(String summary) {
		this.summary = summary;
	}
	public void setSkills(String skills) {
		this.skills = skills;
	}
    
}