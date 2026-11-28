package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.placement.domain.DriveStatus;
import com.placement.domain.PlacementDrive;

public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {

    @Query("""
            SELECT d FROM PlacementDrive d
            JOIN FETCH d.company
            WHERE (:status IS NULL OR d.status = :status)
              AND (:companyId IS NULL OR d.company.id = :companyId)
              AND (
                    :q IS NULL OR :q = '' OR
                    LOWER(d.jobRole) LIKE LOWER(CONCAT('%', :q, '%')) OR
                    LOWER(d.company.name) LIKE LOWER(CONCAT('%', :q, '%'))
              )
            ORDER BY d.driveDate DESC
            """)
    List<PlacementDrive> search(@Param("q") String q,
                                @Param("status") DriveStatus status,
                                @Param("companyId") Long companyId);

    @Query("SELECT d.status, COUNT(d) FROM PlacementDrive d GROUP BY d.status")
    List<Object[]> countByStatus();
}
