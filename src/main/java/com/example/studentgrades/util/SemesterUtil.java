package com.example.studentgrades.util;

import com.example.studentgrades.exception.BusinessException;

public final class SemesterUtil {

    private static final String DEFAULT_SEMESTER = "2026-S1";

    private SemesterUtil() {
    }

    public static String normalize(String semester) {
        if (semester == null || semester.isBlank()) {
            return DEFAULT_SEMESTER;
        }
        String normalized = semester.trim().toUpperCase();
        if (!normalized.matches("\\d{4}-S[12]")) {
            throw new BusinessException("Semester must be like YYYY-S1 or YYYY-S2.");
        }
        return normalized;
    }
}
