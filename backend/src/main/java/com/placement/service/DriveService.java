package com.placement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.domain.Company;
import com.placement.domain.DriveStatus;
import com.placement.domain.PlacementDrive;
import com.placement.dto.DriveRequest;
import com.placement.dto.DriveResponse;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.PlacementDriveRepository;

@Service
@Transactional
public class DriveService {

    private final PlacementDriveRepository driveRepository;
    private final CompanyService companyService;

    public DriveService(PlacementDriveRepository driveRepository, CompanyService companyService) {
        this.driveRepository = driveRepository;
        this.companyService = companyService;
    }

    @Transactional(readOnly = true)
    public List<DriveResponse> search(String q, DriveStatus status, Long companyId) {
        return driveRepository.search(blankToNull(q), status, companyId).stream()
                .map(DriveResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DriveResponse getById(Long id) {
        return DriveResponse.from(find(id));
    }

    public DriveResponse create(DriveRequest request) {
        PlacementDrive drive = new PlacementDrive();
        apply(drive, request);
        return DriveResponse.from(driveRepository.save(drive));
    }

    public DriveResponse update(Long id, DriveRequest request) {
        PlacementDrive drive = find(id);
        apply(drive, request);
        return DriveResponse.from(driveRepository.save(drive));
    }

    public void delete(Long id) {
        PlacementDrive drive = find(id);
        driveRepository.delete(drive);
    }

    public PlacementDrive find(Long id) {
        return driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found: " + id));
    }

    private void apply(PlacementDrive drive, DriveRequest request) {
        Company company = companyService.find(request.getCompanyId());
        drive.setCompany(company);
        drive.setJobRole(request.getJobRole().trim());
        drive.setMinCgpa(request.getMinCgpa());
        drive.setEligibleBranches(request.getEligibleBranches().stream().map(String::trim).toList());
        drive.setDriveDate(request.getDriveDate());
        drive.setStatus(request.getStatus());
        drive.setPackageLpa(request.getPackageLpa());
        drive.setJobLocation(request.getJobLocation() == null ? null : request.getJobLocation().trim());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
