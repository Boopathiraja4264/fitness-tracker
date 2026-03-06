package com.fitnesstracker.repository;

import com.fitnesstracker.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findByUserIdOrderByMuscleGroupAscNameAsc(Long userId);
    List<Exercise> findByUserIdAndMuscleGroup(Long userId, String muscleGroup);
}
