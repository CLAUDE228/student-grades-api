package com.example.studentgrades.service;

import com.example.studentgrades.dto.request.StudentRequest;
import com.example.studentgrades.dto.response.StudentAverageResponse;
import com.example.studentgrades.dto.response.StudentRankingResponse;
import com.example.studentgrades.dto.response.StudentResponse;
import com.example.studentgrades.entity.Student;
import com.example.studentgrades.exception.BusinessException;
import com.example.studentgrades.exception.ResourceNotFoundException;
import com.example.studentgrades.mapper.StudentMapper;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.GradeRepository;
import com.example.studentgrades.repository.StudentRepository;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final EnrollmentRepository enrollmentRepository;

    public StudentService(StudentRepository studentRepository,
                          GradeRepository gradeRepository,
                          EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public StudentResponse create(StudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already used: " + request.getEmail());
        }
        Student student = StudentMapper.toEntity(request);
        if (student.getPaymentRate() == null) {
            student.setPaymentRate(0);
        }
        Student saved = studentRepository.save(student);
        return StudentMapper.toResponse(saved);
    }

    public Page<StudentResponse> getAll(Pageable pageable) {
        return studentRepository.findAll(pageable)
                .map(StudentMapper::toResponse);
    }

    public StudentResponse getById(Long id) {
        Student student = findStudent(id);
        return StudentMapper.toResponse(student);
    }

    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findStudent(id);
        if (studentRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new BusinessException("Email already used: " + request.getEmail());
        }
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setGender(request.getGender());
        student.setNationality(request.getNationality());
        if (request.getPaymentRate() != null) {
            student.setPaymentRate(request.getPaymentRate());
        }
        Student saved = studentRepository.save(student);
        return StudentMapper.toResponse(saved);
    }

    public StudentResponse updatePaymentRate(Long id, Integer paymentRate) {
        if (paymentRate == null || paymentRate < 0 || paymentRate > 100) {
            throw new BusinessException("Payment rate must be between 0 and 100.");
        }
        Student student = findStudent(id);
        student.setPaymentRate(paymentRate);
        Student saved = studentRepository.save(student);
        return StudentMapper.toResponse(saved);
    }

    public void delete(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    public StudentAverageResponse getAverage(Long id, String semester) {
        findStudent(id);
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        double avg = computeOverallAverage(id, normalized);
        return new StudentAverageResponse(id, avg);
    }

    public List<StudentRankingResponse> getTop10(String semester) {
        List<StudentRankingResponse> rankings = getRankings(semester);
        return rankings.stream().limit(10).toList();
    }

    public List<StudentRankingResponse> getRankings(String semester) {
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        List<Student> students = studentRepository.findAll();
        Map<Long, Double> averages = students.stream()
                .collect(java.util.stream.Collectors.toMap(
                        Student::getId,
                        student -> computeOverallAverage(student.getId(), normalized)
                ));

        List<StudentRankingResponse> ranking = students.stream()
                .map(student -> new StudentRankingResponse(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        averages.getOrDefault(student.getId(), 0.0),
                        0
                ))
                .sorted((a, b) -> Double.compare(b.getAverage(), a.getAverage()))
                .toList();

        java.util.List<StudentRankingResponse> ranked = new java.util.ArrayList<>();
        int rank = 1;
        for (StudentRankingResponse row : ranking) {
            ranked.add(new StudentRankingResponse(
                    row.getStudentId(),
                    row.getFirstName(),
                    row.getLastName(),
                    row.getAverage(),
                    rank++
            ));
        }
        return ranked;
    }

    private double computeOverallAverage(Long studentId, String semester) {
        java.util.List<com.example.studentgrades.entity.Enrollment> enrollments =
                enrollmentRepository.findByStudentIdAndSemester(studentId, semester);
        if (enrollments.isEmpty()) {
            return 0.0;
        }
        java.util.List<com.example.studentgrades.entity.Grade> grades =
                gradeRepository.findByStudentIdAndSemester(studentId, semester);
        java.util.Map<Long, java.util.List<com.example.studentgrades.entity.Grade>> byCourse =
                grades.stream().collect(java.util.stream.Collectors.groupingBy(g -> g.getCourse().getId()));

        double sumCourseAvg = 0.0;
        for (com.example.studentgrades.entity.Enrollment enrollment : enrollments) {
            java.util.List<com.example.studentgrades.entity.Grade> courseGrades =
                    byCourse.getOrDefault(enrollment.getCourse().getId(), java.util.List.of());
            double courseAvg = courseGrades.stream()
                    .mapToDouble(com.example.studentgrades.entity.Grade::getValue)
                    .average()
                    .orElse(0.0);
            sumCourseAvg += courseAvg;
        }
        return sumCourseAvg / enrollments.size();
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }
}

