package com.example.studentgrades.dto.response;

public class TopStudentResponse {

    private Long studentId;
    private String firstName;
    private String lastName;
    private Double average;

    public TopStudentResponse(Long studentId, String firstName, String lastName, Double average) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.average = average;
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

    public Double getAverage() {
        return average;
    }
}

