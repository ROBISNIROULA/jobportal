package com.jobportal.recruitment.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "job_seeker_profiles")
public class JobSeekerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String phone;
    private String headline;

    @Column(length = 2000)
    private String summary;

    @Column(length = 1000)
    private String skills;

    private String cvFileName;      // name we generated and stored on disk
    private String cvOriginalName;  // name the user uploaded, used only for display/download
	public Long getId() {
		return id;
	}
	public User getUser() {
		return user;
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
	public String getCvFileName() {
		return cvFileName;
	}
	public String getCvOriginalName() {
		return cvOriginalName;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public void setUser(User user) {
		this.user = user;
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
	public void setCvFileName(String cvFileName) {
		this.cvFileName = cvFileName;
	}
	public void setCvOriginalName(String cvOriginalName) {
		this.cvOriginalName = cvOriginalName;
	}

    
}