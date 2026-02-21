package com.example.studentgrades.dto.response;

public class OverviewStatsResponse {

    private long totalStudents;
    private long totalCourses;
    private long totalGrades;
    private Double overallAverage;

    public OverviewStatsResponse(long totalStudents,
                                 long totalCourses,
                                 long totalGrades,
                                 Double overallAverage) {
        this.totalStudents = totalStudents;
        this.totalCourses = totalCourses;
        this.totalGrades = totalGrades;
        this.overallAverage = overallAverage;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getTotalCourses() {
        return totalCourses;
    }

    public long getTotalGrades() {
        return totalGrades;
    }

    public Double getOverallAverage() {
        return overallAverage;
    }
}
