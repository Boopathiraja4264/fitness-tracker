package com.fitnesstracker.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "weekly_plans")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WeeklyPlan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1=Monday, 2=Tuesday, ... 7=Sunday
    @Column(nullable = false)
    private Integer dayOfWeek;

    @Column(nullable = false)
    private String dayLabel; // e.g. "Chest & Triceps"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
