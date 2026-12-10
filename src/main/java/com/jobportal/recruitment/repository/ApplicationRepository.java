package com.jobportal.recruitment.repository;

import com.jobportal.recruitment.entity.Application;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobIdAndApplicantEmail(Long jobId, String email);

    @EntityGraph(attributePaths = {"job", "job.company", "applicant"})
    List<Application> findByApplicantEmailOrderByAppliedAtDesc(String email);

    @EntityGraph(attributePaths = {"job", "job.company", "applicant"})
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);

    @Modifying
    @Query("delete from Application a where a.job.id = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);
    
    @Modifying
    @Query("delete from Application a where a.job.id in (select j.id from Job j where j.company.id = :companyId)")
    void deleteByCompanyId(@Param("companyId") Long companyId);

    @Query("select a.status, count(a) from Application a group by a.status")
    List<Object[]> countGroupedByStatus();
}