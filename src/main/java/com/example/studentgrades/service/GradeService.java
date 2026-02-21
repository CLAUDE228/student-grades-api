package com.example.studentgrades.service;

import com.example.studentgrades.dto.request.GradeRequest;
import com.example.studentgrades.dto.response.GradeResponse;
import com.example.studentgrades.entity.Course;
import com.example.studentgrades.entity.Grade;
import com.example.studentgrades.entity.Student;
import com.example.studentgrades.exception.BusinessException;
import com.example.studentgrades.exception.ResourceNotFoundException;
import com.example.studentgrades.mapper.GradeMapper;
import com.example.studentgrades.repository.CourseRepository;
import com.example.studentgrades.repository.GradeRepository;
import com.example.studentgrades.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public GradeService(GradeRepository gradeRepository,
                        StudentRepository studentRepository,
                        CourseRepository courseRepository) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public GradeResponse create(GradeRequest request) {
        validateValue(request.getValue());
        Student student = findStudent(request.getStudentId());
        Course course = findCourse(request.getCourseId());

        Grade grade = new Grade();
        grade.setValue(request.getValue());
        grade.setStudent(student);
        grade.setCourse(course);
        grade.setSemester(com.example.studentgrades.util.SemesterUtil.normalize(request.getSemester()));

        Grade saved = gradeRepository.save(grade);
        return GradeMapper.toResponse(saved);
    }

    public Page<GradeResponse> getByStudent(Long studentId, String semester, Pageable pageable) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found: " + studentId);
        }
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        return gradeRepository.findByStudentIdAndSemester(studentId, normalized, pageable)
                .map(GradeMapper::toResponse);
    }

    public Page<GradeResponse> getAll(String semester, Pageable pageable) {
        String normalized = com.example.studentgrades.util.SemesterUtil.normalize(semester);
        return gradeRepository.findBySemester(normalized, pageable)
                .map(GradeMapper::toResponse);
    }

    public GradeResponse update(Long id, GradeRequest request) {
        validateValue(request.getValue());
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found: " + id));

        Student student = findStudent(request.getStudentId());
        Course course = findCourse(request.getCourseId());

        grade.setValue(request.getValue());
        grade.setStudent(student);
        grade.setCourse(course);

        String semester = request.getSemester();
        grade.setSemester(semester == null || semester.isBlank()
                ? grade.getSemester()
                : com.example.studentgrades.util.SemesterUtil.normalize(semester));
        Grade saved = gradeRepository.save(grade);
        return GradeMapper.toResponse(saved);
    }

    public void delete(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade not found: " + id));
        gradeRepository.delete(grade);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
    }

    private void validateValue(Double value) {
        if (value == null || value < 0.0 || value > 20.0) {
            throw new BusinessException("Grade value must be between 0 and 20.");
        }
    }
}

