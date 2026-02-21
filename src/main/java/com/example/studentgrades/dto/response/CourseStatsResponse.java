package com.example.studentgrades.dto.response;

import java.util.List;

public class CourseStatsResponse {

    private Long courseId;
    private String courseName;
    private String courseCode;
    private List<CourseStudentStatsResponse> students;

    public CourseStatsResponse(Long courseId,
                               String courseName,
                               String courseCode,
                               List<CourseStudentStatsResponse> students) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.students = students;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public List<CourseStudentStatsResponse> getStudents() {
        return students;
    }
}
