package com.placement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.placement.domain.ApplicationStatus;
import com.placement.domain.DriveStatus;
import com.placement.dto.ApplicationRequest;
import com.placement.dto.CompanyRequest;
import com.placement.dto.DriveRequest;
import com.placement.dto.StatusUpdateRequest;
import com.placement.dto.StudentRequest;
import com.placement.exception.BusinessException;

@SpringBootTest
@Transactional
class ApplicationServiceTest {

    @Autowired
    private StudentService studentService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private DriveService driveService;
    @Autowired
    private ApplicationService applicationService;

    @Test
    void appliesEligibleStudentAndTracksStatus() {
        Long studentId = studentService.create(student("Eligible", "CSE", 8.8)).getId();
        Long companyId = companyService.create(company()).getId();
        Long driveId = driveService.create(drive(companyId, List.of("CSE", "IT"), 7.0)).getId();

        ApplicationRequest request = new ApplicationRequest();
        request.setStudentId(studentId);
        request.setDriveId(driveId);
        var application = applicationService.create(request);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.APPLIED);

        StatusUpdateRequest status = new StatusUpdateRequest();
        status.setStatus(ApplicationStatus.SELECTED);
        status.setRemarks("Offer accepted");
        assertThat(applicationService.updateStatus(application.getId(), status).getStatus())
                .isEqualTo(ApplicationStatus.SELECTED);
    }

    @Test
    void rejectsIneligibleCgpa() {
        Long studentId = studentService.create(student("Low Cgpa", "CSE", 6.1)).getId();
        Long companyId = companyService.create(company()).getId();
        Long driveId = driveService.create(drive(companyId, List.of("CSE"), 7.5)).getId();

        ApplicationRequest request = new ApplicationRequest();
        request.setStudentId(studentId);
        request.setDriveId(driveId);
        assertThatThrownBy(() -> applicationService.create(request))
                .isInstanceOf(BusinessException.class);
    }

    private StudentRequest student(String name, String branch, double cgpa) {
        StudentRequest request = new StudentRequest();
        request.setFullName(name);
        request.setEmail(name.replace(" ", ".").toLowerCase() + "@campus.edu");
        request.setRollNumber("R" + Math.abs(name.hashCode()));
        request.setBranch(branch);
        request.setCgpa(cgpa);
        request.setGraduationYear(2026);
        return request;
    }

    private CompanyRequest company() {
        CompanyRequest request = new CompanyRequest();
        request.setName("Northwind Labs " + System.nanoTime());
        request.setIndustry("Software");
        request.setLocation("Hyderabad");
        request.setContactEmail("hr@northwind.test");
        return request;
    }

    private DriveRequest drive(Long companyId, List<String> branches, double minCgpa) {
        DriveRequest request = new DriveRequest();
        request.setCompanyId(companyId);
        request.setJobRole("Software Engineer");
        request.setMinCgpa(minCgpa);
        request.setEligibleBranches(branches);
        request.setDriveDate(LocalDate.now().plusDays(10));
        request.setStatus(DriveStatus.UPCOMING);
        request.setPackageLpa(8.0);
        request.setJobLocation("Hyderabad");
        return request;
    }
}
