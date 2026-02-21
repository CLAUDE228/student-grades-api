package com.example.studentgrades.mapper;

import com.example.studentgrades.dto.request.CourseRequest;
import com.example.studentgrades.dto.response.CourseResponse;
import com.example.studentgrades.entity.Course;

public final class CourseMapper {

    private CourseMapper() {
    }

    public static Course toEntity(CourseRequest request) {
        Course course = new Course();
        course.setName(request.getName());
        course.setCode(request.getCode());
        return course;
    }

    public static CourseResponse toResponse(Course course) {
        return new CourseResponse(course.getId(), course.getName(), course.getCode());
    }
}

