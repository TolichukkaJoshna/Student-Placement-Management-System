package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.placement.domain.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
            SELECT c FROM Company c
            WHERE :q IS NULL OR :q = '' OR
                  LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(c.industry) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(c.location) LIKE LOWER(CONCAT('%', :q, '%'))
            ORDER BY c.name
            """)
    List<Company> search(@Param("q") String q);
}
