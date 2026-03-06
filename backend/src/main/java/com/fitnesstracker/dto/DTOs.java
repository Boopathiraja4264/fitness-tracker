package com.fitnesstracker.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

public class DTOs {

    // ── Auth ──────────────────────────────────────────────────────────────
    @Data public static class RegisterRequest {
        @NotBlank private String fullName;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
    }

    @Data public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data public static class AuthResponse {
        private String token; private String email; private String fullName;
        public AuthResponse(String t, String e, String n) { token=t; email=e; fullName=n; }
    }

    // ── Exercise Library ──────────────────────────────────────────────────
    @Data public static class ExerciseRequest {
        @NotBlank private String name;
        @NotBlank private String muscleGroup;
        private String description;
    }

    @Data public static class ExerciseResponse {
        private Long id; private String name; private String muscleGroup; private String description;
    }

    // ── Weekly Plan ───────────────────────────────────────────────────────
    @Data public static class WeeklyPlanRequest {
        @NotNull @Min(1) @Max(7) private Integer dayOfWeek;
        @NotBlank private String dayLabel;
    }

    @Data public static class WeeklyPlanResponse {
        private Long id; private Integer dayOfWeek; private String dayLabel; private String dayName;
    }

    // ── Workout Log ───────────────────────────────────────────────────────
    @Data public static class ExerciseSetRequest {
        @NotNull private Long exerciseId;
        @NotNull @Min(1) private Integer setNumber;
        @NotNull @Min(0) private Integer reps;
        private Double weight;
        private String notes;
    }

    @Data public static class ExerciseSetResponse {
        private Long id; private Long exerciseId; private String exerciseName;
        private String muscleGroup; private Integer setNumber; private Integer reps;
        private Double weight; private String notes;
    }

    @Data public static class WorkoutLogRequest {
        @NotNull private LocalDate date;
        private String notes;
        private List<ExerciseSetRequest> sets;
    }

    @Data public static class WorkoutLogResponse {
        private Long id; private LocalDate date; private String notes;
        private List<ExerciseSetResponse> sets;
    }

    // ── Weight Log ────────────────────────────────────────────────────────
    @Data public static class WeightLogRequest {
        @NotNull private LocalDate date;
        @NotNull @Positive private Double weight;
        private String notes;
    }

    @Data public static class WeightLogResponse {
        private Long id; private LocalDate date; private Double weight; private String notes;
    }
}
