package com.placement.service;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.domain.ApplicationStatus;
import com.placement.domain.DriveStatus;
import com.placement.dto.DashboardStatsResponse;
import com.placement.repository.CompanyRepository;
import com.placement.repository.PlacementDriveRepository;
import com.placement.repository.StudentApplicationRepository;
import com.placement.repository.StudentRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final StudentApplicationRepository applicationRepository;

    public DashboardService(StudentRepository studentRepository,
                            CompanyRepository companyRepository,
                            PlacementDriveRepository driveRepository,
                            StudentApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
    }

    public DashboardStatsResponse stats() {
        DashboardStatsResponse response = new DashboardStatsResponse();
        long students = studentRepository.count();
        long selectedStudents = applicationRepository.countDistinctStudentsByStatus(ApplicationStatus.SELECTED);

        response.setTotalStudents(students);
        response.setTotalCompanies(companyRepository.count());
        response.setTotalDrives(driveRepository.count());
        response.setTotalApplications(applicationRepository.count());
        response.setSelectedCount(selectedStudents);
        response.setPlacementRate(students == 0 ? 0 : round((selectedStudents * 100.0) / students));

        Map<String, Long> applicationsByStatus = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            applicationsByStatus.put(status.name(), 0L);
        }
        for (Object[] row : applicationRepository.countByStatusGrouped()) {
            applicationsByStatus.put(((ApplicationStatus) row[0]).name(), (Long) row[1]);
        }
        response.setApplicationsByStatus(applicationsByStatus);

        Map<String, Long> drivesByStatus = new LinkedHashMap<>();
        for (DriveStatus status : DriveStatus.values()) {
            drivesByStatus.put(status.name(), 0L);
        }
        for (Object[] row : driveRepository.countByStatus()) {
            drivesByStatus.put(((DriveStatus) row[0]).name(), (Long) row[1]);
        }
        response.setDrivesByStatus(drivesByStatus);

        Map<String, Long> studentsByBranch = new LinkedHashMap<>();
        for (Object[] row : studentRepository.countByBranch()) {
            studentsByBranch.put((String) row[0], (Long) row[1]);
        }
        response.setStudentsByBranch(studentsByBranch);
        return response;
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
