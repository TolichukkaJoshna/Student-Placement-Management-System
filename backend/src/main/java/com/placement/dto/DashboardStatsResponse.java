package com.placement.dto;

import java.util.Map;

public class DashboardStatsResponse {

    private long totalStudents;
    private long totalCompanies;
    private long totalDrives;
    private long totalApplications;
    private long selectedCount;
    private double placementRate;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> drivesByStatus;
    private Map<String, Long> studentsByBranch;

    public long getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public long getTotalCompanies() {
        return totalCompanies;
    }

    public void setTotalCompanies(long totalCompanies) {
        this.totalCompanies = totalCompanies;
    }

    public long getTotalDrives() {
        return totalDrives;
    }

    public void setTotalDrives(long totalDrives) {
        this.totalDrives = totalDrives;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getSelectedCount() {
        return selectedCount;
    }

    public void setSelectedCount(long selectedCount) {
        this.selectedCount = selectedCount;
    }

    public double getPlacementRate() {
        return placementRate;
    }

    public void setPlacementRate(double placementRate) {
        this.placementRate = placementRate;
    }

    public Map<String, Long> getApplicationsByStatus() {
        return applicationsByStatus;
    }

    public void setApplicationsByStatus(Map<String, Long> applicationsByStatus) {
        this.applicationsByStatus = applicationsByStatus;
    }

    public Map<String, Long> getDrivesByStatus() {
        return drivesByStatus;
    }

    public void setDrivesByStatus(Map<String, Long> drivesByStatus) {
        this.drivesByStatus = drivesByStatus;
    }

    public Map<String, Long> getStudentsByBranch() {
        return studentsByBranch;
    }

    public void setStudentsByBranch(Map<String, Long> studentsByBranch) {
        this.studentsByBranch = studentsByBranch;
    }
}
