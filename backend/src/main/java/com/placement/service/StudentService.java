package com.placement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.domain.Student;
import com.placement.dto.StudentRequest;
import com.placement.dto.StudentResponse;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.StudentRepository;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> search(String q, String branch) {
        return studentRepository.search(blankToNull(q), blankToNull(branch)).stream()
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        return StudentResponse.from(find(id));
    }

    public StudentResponse create(StudentRequest request) {
        if (studentRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("A student with this email already exists");
        }
        if (studentRepository.existsByRollNumberIgnoreCase(request.getRollNumber())) {
            throw new DuplicateResourceException("A student with this roll number already exists");
        }
        Student student = new Student();
        apply(student, request);
        return StudentResponse.from(studentRepository.save(student));
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = find(id);
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(request.getEmail(), id)) {
            throw new DuplicateResourceException("A student with this email already exists");
        }
        if (studentRepository.existsByRollNumberIgnoreCaseAndIdNot(request.getRollNumber(), id)) {
            throw new DuplicateResourceException("A student with this roll number already exists");
        }
        apply(student, request);
        return StudentResponse.from(studentRepository.save(student));
    }

    public void delete(Long id) {
        Student student = find(id);
        studentRepository.delete(student);
    }

    public Student find(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    private void apply(Student student, StudentRequest request) {
        student.setFullName(request.getFullName().trim());
        student.setEmail(request.getEmail().trim());
        student.setRollNumber(request.getRollNumber().trim());
        student.setBranch(request.getBranch().trim());
        student.setCgpa(request.getCgpa());
        student.setPhone(request.getPhone() == null ? null : request.getPhone().trim());
        student.setGraduationYear(request.getGraduationYear());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
