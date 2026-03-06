package com.fitnesstracker.repository;

import com.fitnesstracker.entity.WeeklyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WeeklyPlanRepository extends JpaRepository<WeeklyPlan, Long> {
    List<WeeklyPlan> findByUserIdOrderByDayOfWeekAsc(Long userId);
    Optional<WeeklyPlan> findByUserIdAndDayOfWeek(Long userId, int dayOfWeek);
}
