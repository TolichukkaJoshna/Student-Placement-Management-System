package com.placement.dto;

import java.time.LocalDate;
import java.util.List;

import com.placement.domain.DriveStatus;
import com.placement.domain.PlacementDrive;

public class DriveResponse {

    private Long id;
    private Long companyId;
    private String companyName;
    private String jobRole;
    private Double minCgpa;
    private List<String> eligibleBranches;
    private LocalDate driveDate;
    private DriveStatus status;
    private Double packageLpa;
    private String jobLocation;

    public static DriveResponse from(PlacementDrive drive) {
        DriveResponse response = new DriveResponse();
        response.setId(drive.getId());
        response.setCompanyId(drive.getCompany().getId());
        response.setCompanyName(drive.getCompany().getName());
        response.setJobRole(drive.getJobRole());
        response.setMinCgpa(drive.getMinCgpa());
        response.setEligibleBranches(drive.getEligibleBranches());
        response.setDriveDate(drive.getDriveDate());
        response.setStatus(drive.getStatus());
        response.setPackageLpa(drive.getPackageLpa());
        response.setJobLocation(drive.getJobLocation());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public Double getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(Double minCgpa) {
        this.minCgpa = minCgpa;
    }

    public List<String> getEligibleBranches() {
        return eligibleBranches;
    }

    public void setEligibleBranches(List<String> eligibleBranches) {
        this.eligibleBranches = eligibleBranches;
    }

    public LocalDate getDriveDate() {
        return driveDate;
    }

    public void setDriveDate(LocalDate driveDate) {
        this.driveDate = driveDate;
    }

    public DriveStatus getStatus() {
        return status;
    }

    public void setStatus(DriveStatus status) {
        this.status = status;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(Double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public String getJobLocation() {
        return jobLocation;
    }

    public void setJobLocation(String jobLocation) {
        this.jobLocation = jobLocation;
    }
}
