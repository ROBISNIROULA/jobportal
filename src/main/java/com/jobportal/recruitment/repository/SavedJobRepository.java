package com.jobportal.recruitment.repository;

import com.jobportal.recruitment.entity.SavedJob;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {

    boolean existsByUserEmailAndJobId(String email, Long jobId);

    Optional<SavedJob> findByUserEmailAndJobId(String email, Long jobId);

    @EntityGraph(attributePaths = {"job", "job.company"})
    List<SavedJob> findByUserEmailOrderBySavedAtDesc(String email);

    @Modifying
    @Query("delete from SavedJob s where s.job.id = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);
    
    @Modifying
    @Query("delete from SavedJob s where s.job.id in (select j.id from Job j where j.company.id = :companyId)")
    void deleteByCompanyId(@Param("companyId") Long companyId);
    
}