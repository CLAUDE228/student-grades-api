package com.example.studentgrades.dto.response;

public class GradeResponse {

    private Long id;
    private Double value;
    private Long studentId;
    private Long courseId;
    private String semester;

    public GradeResponse(Long id, Double value, Long studentId, Long courseId, String semester) {
        this.id = id;
        this.value = value;
        this.studentId = studentId;
        this.courseId = courseId;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public Double getValue() {
        return value;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getSemester() {
        return semester;
    }
}

