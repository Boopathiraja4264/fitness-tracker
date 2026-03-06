package com.fitnesstracker.repository;

import com.fitnesstracker.entity.WorkoutLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {
    List<WorkoutLog> findByUserIdOrderByDateDesc(Long userId);
    Optional<WorkoutLog> findByUserIdAndDate(Long userId, LocalDate date);
    List<WorkoutLog> findByUserIdAndDateBetweenOrderByDateAsc(Long userId, LocalDate start, LocalDate end);

    @Query("SELECT w FROM WorkoutLog w LEFT JOIN FETCH w.sets s LEFT JOIN FETCH s.exercise WHERE w.user.id = :userId AND w.date = :date")
    Optional<WorkoutLog> findByUserIdAndDateWithSets(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Query("SELECT w FROM WorkoutLog w LEFT JOIN FETCH w.sets s LEFT JOIN FETCH s.exercise WHERE w.user.id = :userId AND w.date BETWEEN :start AND :end ORDER BY w.date ASC")
    List<WorkoutLog> findByUserIdAndDateRangeWithSets(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
