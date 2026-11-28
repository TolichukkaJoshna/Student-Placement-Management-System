package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.placement.domain.ApplicationStatus;
import com.placement.domain.StudentApplication;

public interface StudentApplicationRepository extends JpaRepository<StudentApplication, Long> {

    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);

    long countByStatus(ApplicationStatus status);

    @Query("SELECT COUNT(DISTINCT a.student.id) FROM StudentApplication a WHERE a.status = :status")
    long countDistinctStudentsByStatus(@Param("status") ApplicationStatus status);

    @Query("""
            SELECT a FROM StudentApplication a
            JOIN FETCH a.student
            JOIN FETCH a.drive d
            JOIN FETCH d.company
            WHERE (:status IS NULL OR a.status = :status)
              AND (:studentId IS NULL OR a.student.id = :studentId)
              AND (:driveId IS NULL OR a.drive.id = :driveId)
            ORDER BY a.appliedAt DESC
            """)
    List<StudentApplication> search(@Param("status") ApplicationStatus status,
                                    @Param("studentId") Long studentId,
                                    @Param("driveId") Long driveId);

    @Query("SELECT a.status, COUNT(a) FROM StudentApplication a GROUP BY a.status")
    List<Object[]> countByStatusGrouped();
}
