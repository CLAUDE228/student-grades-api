package com.example.studentgrades.service;

import com.example.studentgrades.entity.Semester;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.GradeRepository;
import com.example.studentgrades.repository.SemesterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MigrationService {

    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;
    private final SemesterRepository semesterRepository;

    public MigrationService(EnrollmentRepository enrollmentRepository,
                            GradeRepository gradeRepository,
                            SemesterRepository semesterRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.gradeRepository = gradeRepository;
        this.semesterRepository = semesterRepository;
    }

    @Transactional
    public int backfillSemester(String semester) {
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        if (!semesterRepository.existsById(normalized)) {
            semesterRepository.save(new Semester(normalized));
        }
        int updatedEnrollments = enrollmentRepository.backfillSemester(normalized);
        int updatedGrades = gradeRepository.backfillSemester(normalized);
        return updatedEnrollments + updatedGrades;
    }
}
