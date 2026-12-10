package com.example.healthplan.activity;

import java.time.LocalDate;

public record DailyActivityResponse(
        String userId,
        LocalDate activityDate,
        String timeZone,
        int steps,
        int exerciseMinutes,
        boolean updated
) {
}
