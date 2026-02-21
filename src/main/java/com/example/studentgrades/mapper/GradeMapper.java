package com.example.studentgrades.mapper;

import com.example.studentgrades.dto.response.GradeResponse;
import com.example.studentgrades.entity.Grade;

public final class GradeMapper {

    private GradeMapper() {
    }

    public static GradeResponse toResponse(Grade grade) {
        return new GradeResponse(
                grade.getId(),
                grade.getValue(),
                grade.getStudent().getId(),
                grade.getCourse().getId(),
                grade.getSemester()
        );
    }
}

