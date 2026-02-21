package com.example.studentgrades.dto.response;

import java.util.List;

public class CourseStudentStatsResponse {

    private Long studentId;
    private String firstName;
    private String lastName;
    private String email;
    private Double courseAverage;
    private Double overallAverage;
    private int rank;
    private List<GradeResponse> grades;

    public CourseStudentStatsResponse(Long studentId,
                                      String firstName,
                                      String lastName,
                                      String email,
                                      Double courseAverage,
                                      Double overallAverage,
                                      int rank,
                                      List<GradeResponse> grades) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.courseAverage = courseAverage;
        this.overallAverage = overallAverage;
        this.rank = rank;
        this.grades = grades;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public Double getCourseAverage() {
        return courseAverage;
    }

    public Double getOverallAverage() {
        return overallAverage;
    }

    public int getRank() {
        return rank;
    }

    public List<GradeResponse> getGrades() {
        return grades;
    }
}
