package com.fitnesstracker.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "exercise_sets")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ExerciseSet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_log_id", nullable = false)
    private WorkoutLog workoutLog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(nullable = false)
    private Integer setNumber;

    @Column(nullable = false)
    private Integer reps;

    private Double weight; // in kg, nullable for bodyweight exercises

    private String notes;
}
