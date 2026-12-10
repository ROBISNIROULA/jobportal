package com.jobportal.recruitment.dto;

public class ProfileResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String headline;
    private String summary;
    private String skills;
    private boolean hasCv;
    private String cvOriginalName;

    public ProfileResponseDto(Long id, String fullName, String email, String phone, String headline,
                              String summary, String skills, boolean hasCv, String cvOriginalName) {
        this.id = id; this.fullName = fullName; this.email = email; this.phone = phone;
        this.headline = headline; this.summary = summary; this.skills = skills;
        this.hasCv = hasCv; this.cvOriginalName = cvOriginalName;
    }

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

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

	public boolean isHasCv() {
		return hasCv;
	}

	public String getCvOriginalName() {
		return cvOriginalName;
	}
   
}