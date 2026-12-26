package com.charvie.jobtracker.application;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // The entity graph loads the company in the same query (avoids N+1 selects)
    @Override
    @EntityGraph(attributePaths = "company")
    Page<JobApplication> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "company")
    Page<JobApplication> findByStatus(ApplicationStatus status, Pageable pageable);

    boolean existsByCompanyId(Long companyId);

    @Query("""
            select new com.charvie.jobtracker.application.StatusCount(a.status, count(a))
            from JobApplication a
            group by a.status
            """)
    List<StatusCount> countByStatus();
}
