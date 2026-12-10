package com.jobportal.recruitment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.jobportal.recruitment.entity.Company;

public interface CompanyRepository extends JpaRepository<Company, Long>{

	boolean existsByOwnerEmail(String email);
	Optional<Company>findByOwnerEmail(String email);
	
	@EntityGraph(attributePaths = "owner")
	List<Company> findAllByOrderByNameAsc();
}
