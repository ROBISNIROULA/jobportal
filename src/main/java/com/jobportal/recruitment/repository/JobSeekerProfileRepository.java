package com.jobportal.recruitment.repository;

import com.jobportal.recruitment.entity.JobSeekerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JobSeekerProfileRepository extends JpaRepository<JobSeekerProfile, Long> {
    Optional<JobSeekerProfile> findByUserEmail(String email);
    
    @Query("select p.user.email, p.phone from JobSeekerProfile p where p.user.email in :emails")
    List<Object[]> findPhonesByEmails(@Param("emails") Collection<String> emails);
}