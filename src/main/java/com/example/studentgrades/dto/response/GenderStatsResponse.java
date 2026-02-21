package com.example.studentgrades.dto.response;

public class GenderStatsResponse {

    private long male;
    private long female;
    private long other;

    public GenderStatsResponse(long male, long female, long other) {
        this.male = male;
        this.female = female;
        this.other = other;
    }

    public long getMale() {
        return male;
    }

    public long getFemale() {
        return female;
    }

    public long getOther() {
        return other;
    }
}
