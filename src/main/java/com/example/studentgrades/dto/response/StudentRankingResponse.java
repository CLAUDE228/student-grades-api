package com.example.studentgrades.dto.response;

public class StudentRankingResponse {

    private Long studentId;
    private String firstName;
    private String lastName;
    private Double average;
    private int rank;

    public StudentRankingResponse(Long studentId,
                                  String firstName,
                                  String lastName,
                                  Double average,
                                  int rank) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.average = average;
        this.rank = rank;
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

    public int getRank() {
        return rank;
    }
}
