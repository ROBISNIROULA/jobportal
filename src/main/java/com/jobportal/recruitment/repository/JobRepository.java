package com.jobportal.recruitment.repository;

import com.jobportal.recruitment.entity.Job;
import com.jobportal.recruitment.entity.JobType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    @EntityGraph(attributePaths = "company")
    @Query("""
        select j from Job j
        where j.active = true
          and lower(j.title) like lower(concat('%', :keyword, '%'))
          and lower(coalesce(j.location, '')) like lower(concat('%', :location, '%'))
          and (:type is null or j.jobType = :type)
        order by j.createdAt desc
        """)
    List<Job> search(@Param("keyword") String keyword,
                     @Param("location") String location,
                     @Param("type") JobType type);

    @EntityGraph(attributePaths = "company")
    List<Job> findByCompanyOwnerEmailOrderByCreatedAtDesc(String email);
    
    @EntityGraph(attributePaths = "company")
    List<Job> findAllByOrderByCreatedAtDesc();

    @Modifying
    @Query("delete from Job j where j.company.id = :companyId")
    void deleteByCompanyId(@Param("companyId") Long companyId);
}