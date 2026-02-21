package com.example.studentgrades.dto.response;

public class RegistrationResponse {

    private Long studentId;
    private Long enrollmentId;

    public RegistrationResponse(Long studentId, Long enrollmentId) {
        this.studentId = studentId;
        this.enrollmentId = enrollmentId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }
}
