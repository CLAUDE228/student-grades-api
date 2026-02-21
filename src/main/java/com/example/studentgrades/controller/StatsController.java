package com.example.studentgrades.controller;

import com.example.studentgrades.dto.response.GenderStatsResponse;
import com.example.studentgrades.dto.response.OverviewStatsResponse;
import com.example.studentgrades.entity.Gender;
import com.example.studentgrades.repository.CourseRepository;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.GradeRepository;
import com.example.studentgrades.repository.StudentRepository;
import com.example.studentgrades.util.SemesterUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;
    private final EnrollmentRepository enrollmentRepository;

    public StatsController(StudentRepository studentRepository,
                           CourseRepository courseRepository,
                           GradeRepository gradeRepository,
                           EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @GetMapping("/overview")
    public OverviewStatsResponse getOverview(@RequestParam(required = false) String semester) {
        String normalized = SemesterUtil.normalize(semester);
        long totalStudents = enrollmentRepository.countDistinctStudentBySemester(normalized);
        long totalCourses = courseRepository.count();
        long totalGrades = gradeRepository.countBySemester(normalized);
        Double overallAvg = gradeRepository.findOverallAverageBySemester(normalized);
        return new OverviewStatsResponse(totalStudents, totalCourses, totalGrades, overallAvg == null ? 0.0 : overallAvg);
    }

    @GetMapping("/gender")
    public GenderStatsResponse getGenderStats(@RequestParam(required = false) String semester) {
        String normalized = SemesterUtil.normalize(semester);
        long male = enrollmentRepository.countDistinctStudentBySemesterAndGender(normalized, Gender.MALE);
        long female = enrollmentRepository.countDistinctStudentBySemesterAndGender(normalized, Gender.FEMALE);
        long other = enrollmentRepository.countDistinctStudentBySemesterAndGender(normalized, Gender.OTHER);
        return new GenderStatsResponse(male, female, other);
    }
}
