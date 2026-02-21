package com.example.studentgrades.repository;

import com.example.studentgrades.dto.response.TopStudentResponse;
import com.example.studentgrades.entity.Grade;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByStudentId(Long studentId);

    Page<Grade> findByStudentId(Long studentId, Pageable pageable);

    List<Grade> findByCourseId(Long courseId);

    List<Grade> findByStudentIdAndSemester(Long studentId, String semester);

    Page<Grade> findByStudentIdAndSemester(Long studentId, String semester, Pageable pageable);

    List<Grade> findByCourseIdAndSemester(Long courseId, String semester);

    Page<Grade> findBySemester(String semester, Pageable pageable);

    long countBySemester(String semester);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("update Grade g set g.semester = :semester where g.semester is null or g.semester = ''")
    int backfillSemester(@org.springframework.data.repository.query.Param("semester") String semester);

    @Query("select avg(g.value) from Grade g where g.student.id = :studentId")
    Double findAverageByStudentId(@Param("studentId") Long studentId);

    @Query("select coalesce(sum(g.value), 0) from Grade g where g.student.id = :studentId")
    Double findSumByStudentId(@Param("studentId") Long studentId);

    @Query("select avg(g.value) from Grade g")
    Double findOverallAverage();

    @Query("select avg(g.value) from Grade g where g.semester = :semester")
    Double findOverallAverageBySemester(@Param("semester") String semester);

    @Query("""
            select new com.example.studentgrades.dto.response.TopStudentResponse(
                g.student.id,
                g.student.firstName,
                g.student.lastName,
                avg(g.value)
            )
            from Grade g
            group by g.student.id, g.student.firstName, g.student.lastName
            order by avg(g.value) desc
            """)
    List<TopStudentResponse> findTopStudents(Pageable pageable);

    @Query("""
            select new com.example.studentgrades.dto.response.TopStudentResponse(
                g.student.id,
                g.student.firstName,
                g.student.lastName,
                avg(g.value)
            )
            from Grade g
            where g.semester = :semester
            group by g.student.id, g.student.firstName, g.student.lastName
            order by avg(g.value) desc
            """)
    List<TopStudentResponse> findTopStudentsBySemester(@Param("semester") String semester, Pageable pageable);
}

