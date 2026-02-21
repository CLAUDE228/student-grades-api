package com.example.studentgrades.mapper;

import com.example.studentgrades.dto.request.StudentRequest;
import com.example.studentgrades.dto.response.StudentResponse;
import com.example.studentgrades.entity.Student;

public final class StudentMapper {

    private StudentMapper() {
    }

    public static Student toEntity(StudentRequest request) {
        Student student = new Student();
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setGender(request.getGender());
        student.setNationality(request.getNationality());
        student.setPaymentRate(request.getPaymentRate());
        return student;
    }

    public static StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getGender() == null ? null : student.getGender().name(),
                student.getNationality(),
                student.getPaymentRate() == null ? 20 : student.getPaymentRate()
        );
    }
}

