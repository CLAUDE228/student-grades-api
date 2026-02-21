package com.example.studentgrades.service;

import com.example.studentgrades.dto.request.EnrollmentRequest;
import com.example.studentgrades.dto.response.EnrollmentResponse;
import com.example.studentgrades.entity.Course;
import com.example.studentgrades.entity.Enrollment;
import com.example.studentgrades.entity.Student;
import com.example.studentgrades.exception.BusinessException;
import com.example.studentgrades.exception.ResourceNotFoundException;
import com.example.studentgrades.repository.CourseRepository;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.StudentRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public EnrollmentResponse create(EnrollmentRequest request) {
        String semester = com.example.studentgrades.util.SemesterUtil.normalize(request.getSemester());
        if (enrollmentRepository.existsByStudentIdAndCourseIdAndSemester(
                request.getStudentId(), request.getCourseId(), semester)) {
            throw new BusinessException("Student already enrolled in this course.");
        }
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.getStudentId()));
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledAt(LocalDateTime.now());
        enrollment.setSemester(semester);
        Enrollment saved = enrollmentRepository.save(enrollment);

        return toResponse(saved);
    }

    public List<EnrollmentResponse> getByCourse(Long courseId, String semester) {
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        return enrollmentRepository.findByCourseIdAndSemester(courseId, normalized)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<EnrollmentResponse> getAll(String semester) {
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        return enrollmentRepository.findBySemester(normalized)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        String studentName = enrollment.getStudent().getFirstName() + " " + enrollment.getStudent().getLastName();
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                studentName,
                enrollment.getStudent().getGender().name(),
                enrollment.getStudent().getNationality(),
                enrollment.getStudent().getPaymentRate() == null ? 20 : enrollment.getStudent().getPaymentRate(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getCode(),
                enrollment.getEnrolledAt().toString(),
                enrollment.getSemester()
        );
    }
}
