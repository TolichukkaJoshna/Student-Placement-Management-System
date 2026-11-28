package com.placement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.placement.domain.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByRollNumberIgnoreCaseAndIdNot(String rollNumber, Long id);

    @Query("""
            SELECT s FROM Student s
            WHERE (:branch IS NULL OR :branch = '' OR LOWER(s.branch) = LOWER(:branch))
              AND (
                    :q IS NULL OR :q = '' OR
                    LOWER(s.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR
                    LOWER(s.email) LIKE LOWER(CONCAT('%', :q, '%')) OR
                    LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :q, '%'))
              )
            ORDER BY s.fullName
            """)
    List<Student> search(@Param("q") String q, @Param("branch") String branch);

    @Query("SELECT s.branch, COUNT(s) FROM Student s GROUP BY s.branch")
    List<Object[]> countByBranch();

    Optional<Student> findByEmailIgnoreCase(String email);
}
