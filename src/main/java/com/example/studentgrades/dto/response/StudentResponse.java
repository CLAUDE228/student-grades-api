package com.example.studentgrades.dto.response;

public class StudentResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String gender;
    private String nationality;
    private Integer paymentRate;

    public StudentResponse(Long id,
                           String firstName,
                           String lastName,
                           String email,
                           String gender,
                           String nationality,
                           Integer paymentRate) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.gender = gender;
        this.nationality = nationality;
        this.paymentRate = paymentRate;
    }

    public Long getId() {
        return id;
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

    public String getGender() {
        return gender;
    }

    public String getNationality() {
        return nationality;
    }

    public Integer getPaymentRate() {
        return paymentRate;
    }
}

