package com.example.studentgrades.service;

import com.example.studentgrades.dto.request.RegistrationRequest;
import com.example.studentgrades.dto.response.RegistrationResponse;
import com.example.studentgrades.entity.Course;
import com.example.studentgrades.entity.Enrollment;
import com.example.studentgrades.entity.Student;
import com.example.studentgrades.exception.BusinessException;
import com.example.studentgrades.exception.ResourceNotFoundException;
import com.example.studentgrades.repository.CourseRepository;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.StudentRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public RegistrationService(StudentRepository studentRepository,
                               CourseRepository courseRepository,
                               EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public RegistrationResponse register(RegistrationRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already used: " + request.getEmail());
        }
        String semester = com.example.studentgrades.util.SemesterUtil.normalize(request.getSemester());

        Student student = new Student();
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setGender(request.getGender());
        student.setNationality(request.getNationality());
        student.setPaymentRate(request.getPaymentRate());

        Student savedStudent = studentRepository.save(student);

        Long firstEnrollmentId = null;
        for (Long courseId : request.getCourseIds()) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
            if (enrollmentRepository.existsByStudentIdAndCourseIdAndSemester(savedStudent.getId(), courseId, semester)) {
                continue;
            }
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(savedStudent);
            enrollment.setCourse(course);
            enrollment.setEnrolledAt(LocalDateTime.now());
            enrollment.setSemester(semester);
            Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
            if (firstEnrollmentId == null) {
                firstEnrollmentId = savedEnrollment.getId();
            }
        }

        return new RegistrationResponse(savedStudent.getId(), firstEnrollmentId);
    }
}
