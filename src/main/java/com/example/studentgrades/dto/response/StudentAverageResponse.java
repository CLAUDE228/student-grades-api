package com.example.studentgrades.dto.response;

public class StudentAverageResponse {

    private Long studentId;
    private Double average;

    public StudentAverageResponse(Long studentId, Double average) {
        this.studentId = studentId;
        this.average = average;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Double getAverage() {
        return average;
    }
}

