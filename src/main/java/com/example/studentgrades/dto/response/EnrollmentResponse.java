package com.example.studentgrades.dto.response;

public class EnrollmentResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private String gender;
    private String nationality;
    private Integer paymentRate;
    private Long courseId;
    private String courseCode;
    private String enrolledAt;
    private String semester;

    public EnrollmentResponse(Long id,
                              Long studentId,
                              String studentName,
                              String gender,
                              String nationality,
                              Integer paymentRate,
                              Long courseId,
                              String courseCode,
                              String enrolledAt,
                              String semester) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.gender = gender;
        this.nationality = nationality;
        this.paymentRate = paymentRate;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.enrolledAt = enrolledAt;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getGender() {
        return gender;
    }

    public String getNationality() {
        return nationality;
    }

    public Integer getPaymentRate() {
        return paymentRate;
    }

    public Long getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getEnrolledAt() {
        return enrolledAt;
    }

    public String getSemester() {
        return semester;
    }
}
