package com.placement.dto;

import java.time.Instant;

import com.placement.domain.ApplicationStatus;
import com.placement.domain.StudentApplication;

public class ApplicationResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String branch;
    private Double cgpa;
    private Long driveId;
    private String companyName;
    private String jobRole;
    private ApplicationStatus status;
    private Instant appliedAt;
    private String remarks;

    public static ApplicationResponse from(StudentApplication application) {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(application.getId());
        response.setStudentId(application.getStudent().getId());
        response.setStudentName(application.getStudent().getFullName());
        response.setRollNumber(application.getStudent().getRollNumber());
        response.setBranch(application.getStudent().getBranch());
        response.setCgpa(application.getStudent().getCgpa());
        response.setDriveId(application.getDrive().getId());
        response.setCompanyName(application.getDrive().getCompany().getName());
        response.setJobRole(application.getDrive().getJobRole());
        response.setStatus(application.getStatus());
        response.setAppliedAt(application.getAppliedAt());
        response.setRemarks(application.getRemarks());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public Long getDriveId() {
        return driveId;
    }

    public void setDriveId(Long driveId) {
        this.driveId = driveId;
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

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(Instant appliedAt) {
        this.appliedAt = appliedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
