package com.placement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.domain.ApplicationStatus;
import com.placement.domain.PlacementDrive;
import com.placement.domain.Student;
import com.placement.domain.StudentApplication;
import com.placement.dto.ApplicationRequest;
import com.placement.dto.ApplicationResponse;
import com.placement.dto.StatusUpdateRequest;
import com.placement.exception.BusinessException;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.StudentApplicationRepository;

@Service
@Transactional
public class ApplicationService {

    private final StudentApplicationRepository applicationRepository;
    private final StudentService studentService;
    private final DriveService driveService;

    public ApplicationService(StudentApplicationRepository applicationRepository,
                              StudentService studentService,
                              DriveService driveService) {
        this.applicationRepository = applicationRepository;
        this.studentService = studentService;
        this.driveService = driveService;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> search(ApplicationStatus status, Long studentId, Long driveId) {
        return applicationRepository.search(status, studentId, driveId).stream()
                .map(ApplicationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getById(Long id) {
        return ApplicationResponse.from(find(id));
    }

    public ApplicationResponse create(ApplicationRequest request) {
        if (applicationRepository.existsByStudentIdAndDriveId(request.getStudentId(), request.getDriveId())) {
            throw new DuplicateResourceException("This student has already applied to the selected drive");
        }
        Student student = studentService.find(request.getStudentId());
        PlacementDrive drive = driveService.find(request.getDriveId());

        if (student.getCgpa() < drive.getMinCgpa()) {
            throw new BusinessException("Student CGPA does not meet the drive minimum of " + drive.getMinCgpa());
        }
        List<String> branches = drive.getEligibleBranches();
        boolean eligible = branches.stream().anyMatch(b -> b.equalsIgnoreCase(student.getBranch())
                || b.equalsIgnoreCase("ALL"));
        if (!eligible) {
            throw new BusinessException("Student branch is not eligible for this drive");
        }

        StudentApplication application = new StudentApplication();
        application.setStudent(student);
        application.setDrive(drive);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setRemarks(request.getRemarks());
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    public ApplicationResponse updateStatus(Long id, StatusUpdateRequest request) {
        StudentApplication application = find(id);
        application.setStatus(request.getStatus());
        if (request.getRemarks() != null) {
            application.setRemarks(request.getRemarks());
        }
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    public void delete(Long id) {
        StudentApplication application = find(id);
        applicationRepository.delete(application);
    }

    private StudentApplication find(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
    }
}
