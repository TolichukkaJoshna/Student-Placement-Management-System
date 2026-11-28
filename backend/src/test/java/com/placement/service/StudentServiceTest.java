package com.placement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.StudentRequest;
import com.placement.dto.StudentResponse;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;

@SpringBootTest
@Transactional
class StudentServiceTest {

    @Autowired
    private StudentService studentService;

    @Test
    void createSearchUpdateAndDeleteStudent() {
        StudentRequest request = sample("Ada Lovelace", "ada@campus.edu", "CSE21A01", "CSE");
        StudentResponse created = studentService.create(request);
        assertThat(created.getId()).isNotNull();
        assertThat(studentService.search("Ada", "CSE")).hasSize(1);

        request.setFullName("Ada L.");
        StudentResponse updated = studentService.update(created.getId(), request);
        assertThat(updated.getFullName()).isEqualTo("Ada L.");

        studentService.delete(created.getId());
        assertThatThrownBy(() -> studentService.getById(created.getId()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rejectsDuplicateEmail() {
        studentService.create(sample("One", "same@campus.edu", "R1", "ECE"));
        assertThatThrownBy(() -> studentService.create(sample("Two", "same@campus.edu", "R2", "ECE")))
                .isInstanceOf(DuplicateResourceException.class);
    }

    private StudentRequest sample(String name, String email, String roll, String branch) {
        StudentRequest request = new StudentRequest();
        request.setFullName(name);
        request.setEmail(email);
        request.setRollNumber(roll);
        request.setBranch(branch);
        request.setCgpa(8.5);
        request.setPhone("9876543210");
        request.setGraduationYear(2026);
        return request;
    }
}
