package com.example.studentgrades.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class SemesterRequest {

    @NotBlank
    @Pattern(regexp = "\\\\d{4}-S[12]")
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
