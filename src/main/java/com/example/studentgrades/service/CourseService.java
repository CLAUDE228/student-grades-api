package com.example.studentgrades.service;

import com.example.studentgrades.dto.request.CourseRequest;
import com.example.studentgrades.dto.response.CourseResponse;
import com.example.studentgrades.dto.response.CourseStatsResponse;
import com.example.studentgrades.dto.response.CourseStudentStatsResponse;
import com.example.studentgrades.dto.response.GradeResponse;
import com.example.studentgrades.entity.Course;
import com.example.studentgrades.entity.Enrollment;
import com.example.studentgrades.entity.Grade;
import com.example.studentgrades.exception.BusinessException;
import com.example.studentgrades.exception.ResourceNotFoundException;
import com.example.studentgrades.mapper.CourseMapper;
import com.example.studentgrades.mapper.GradeMapper;
import com.example.studentgrades.repository.CourseRepository;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.GradeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;

    public CourseService(CourseRepository courseRepository,
                         EnrollmentRepository enrollmentRepository,
                         GradeRepository gradeRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.gradeRepository = gradeRepository;
    }

    public CourseResponse create(CourseRequest request) {
        if (courseRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Course code already used: " + request.getCode());
        }
        Course course = CourseMapper.toEntity(request);
        Course saved = courseRepository.save(course);
        return CourseMapper.toResponse(saved);
    }

    public Page<CourseResponse> getAll(Pageable pageable) {
        return courseRepository.findAll(pageable)
                .map(CourseMapper::toResponse);
    }

    public CourseResponse getById(Long id) {
        Course course = findCourse(id);
        return CourseMapper.toResponse(course);
    }

    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findCourse(id);
        if (courseRepository.existsByCodeAndIdNot(request.getCode(), id)) {
            throw new BusinessException("Course code already used: " + request.getCode());
        }
        course.setName(request.getName());
        course.setCode(request.getCode());
        Course saved = courseRepository.save(course);
        return CourseMapper.toResponse(saved);
    }

    public void delete(Long id) {
        Course course = findCourse(id);
        courseRepository.delete(course);
    }

    public CourseStatsResponse getCourseStats(Long courseId, String semester) {
        Course course = findCourse(courseId);
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        java.util.List<Enrollment> enrollments = enrollmentRepository.findByCourseIdAndSemester(courseId, normalized);
        java.util.List<Grade> grades = gradeRepository.findByCourseIdAndSemester(courseId, normalized);

        java.util.Map<Long, java.util.List<Grade>> gradesByStudent = grades.stream()
                .collect(java.util.stream.Collectors.groupingBy(g -> g.getStudent().getId()));

        java.util.List<CourseStudentStatsResponse> students = new java.util.ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            Long studentId = enrollment.getStudent().getId();
            java.util.List<Grade> studentGrades = gradesByStudent.getOrDefault(studentId, java.util.List.of());
            double courseAvg = studentGrades.stream()
                    .mapToDouble(Grade::getValue)
                    .average()
                    .orElse(0.0);
            double overallAvg = computeOverallAverage(studentId, normalized);
            java.util.List<GradeResponse> gradeResponses = studentGrades.stream()
                    .map(GradeMapper::toResponse)
                    .collect(java.util.stream.Collectors.toList());

            students.add(new CourseStudentStatsResponse(
                    studentId,
                    enrollment.getStudent().getFirstName(),
                    enrollment.getStudent().getLastName(),
                    enrollment.getStudent().getEmail(),
                    courseAvg,
                    overallAvg,
                    0,
                    gradeResponses
            ));
        }

        students.sort((a, b) -> Double.compare(b.getOverallAverage(), a.getOverallAverage()));
        java.util.List<CourseStudentStatsResponse> ranked = new java.util.ArrayList<>();
        int rank = 1;
        for (CourseStudentStatsResponse student : students) {
            ranked.add(new CourseStudentStatsResponse(
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getCourseAverage(),
                    student.getOverallAverage(),
                    rank++,
                    student.getGrades()
            ));
        }

        return new CourseStatsResponse(course.getId(), course.getName(), course.getCode(), ranked);
    }

    public java.util.List<CourseStatsResponse> getAllCourseStats(String semester) {
        java.util.List<Course> courses = courseRepository.findAll();
        return courses.stream()
                .map(course -> getCourseStats(course.getId(), semester))
                .collect(java.util.stream.Collectors.toList());
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
    }

    private double computeOverallAverage(Long studentId, String semester) {
        java.util.List<Enrollment> enrollments = enrollmentRepository.findByStudentIdAndSemester(studentId, semester);
        if (enrollments.isEmpty()) {
            return 0.0;
        }
        java.util.List<Grade> grades = gradeRepository.findByStudentIdAndSemester(studentId, semester);
        java.util.Map<Long, java.util.List<Grade>> byCourse =
                grades.stream().collect(java.util.stream.Collectors.groupingBy(g -> g.getCourse().getId()));

        double sumCourseAvg = 0.0;
        for (Enrollment enrollment : enrollments) {
            java.util.List<Grade> courseGrades =
                    byCourse.getOrDefault(enrollment.getCourse().getId(), java.util.List.of());
            double courseAvg = courseGrades.stream()
                    .mapToDouble(Grade::getValue)
                    .average()
                    .orElse(0.0);
            sumCourseAvg += courseAvg;
        }
        return sumCourseAvg / enrollments.size();
    }
}

