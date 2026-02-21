package com.example.studentgrades.repository;

import com.example.studentgrades.entity.Enrollment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudentIdAndCourseIdAndSemester(Long studentId, Long courseId, String semester);

    List<Enrollment> findByCourseIdAndSemester(Long courseId, String semester);

    long countByStudentId(Long studentId);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByStudentIdAndSemester(Long studentId, String semester);

    List<Enrollment> findBySemester(String semester);

    @org.springframework.data.jpa.repository.Query("select count(distinct e.student.id) from Enrollment e where e.semester = :semester")
    long countDistinctStudentBySemester(@org.springframework.data.repository.query.Param("semester") String semester);

    @org.springframework.data.jpa.repository.Query("select count(distinct e.student.id) from Enrollment e where e.semester = :semester and e.student.gender = :gender")
    long countDistinctStudentBySemesterAndGender(@org.springframework.data.repository.query.Param("semester") String semester,
                                                 @org.springframework.data.repository.query.Param("gender") com.example.studentgrades.entity.Gender gender);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("update Enrollment e set e.semester = :semester where e.semester is null or e.semester = ''")
    int backfillSemester(@org.springframework.data.repository.query.Param("semester") String semester);
}
