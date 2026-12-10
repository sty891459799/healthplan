package com.example.healthplan.activity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DailyActivityRequest(
        @NotNull LocalDate activityDate,
        @NotBlank String timeZone,
        @NotNull @Min(0) Integer steps,
        @NotNull @Min(0) Integer exerciseMinutes
) {
}
