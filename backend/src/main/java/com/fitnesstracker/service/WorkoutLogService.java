package com.fitnesstracker.service;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.entity.*;
import com.fitnesstracker.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkoutLogService {
    @Autowired private WorkoutLogRepository logRepo;
    @Autowired private AuthService authService;
    @Autowired private ExerciseService exerciseService;

    @Transactional
    public WorkoutLogResponse save(String email, WorkoutLogRequest req) {
        User user = authService.getUser(email);
        WorkoutLog log = logRepo.findByUserIdAndDate(user.getId(), req.getDate())
                .orElse(WorkoutLog.builder().date(req.getDate()).user(user).build());
        log.setNotes(req.getNotes());

        if (log.getSets() != null) log.getSets().clear();
        else log.setSets(new ArrayList<>());

        WorkoutLog saved = logRepo.save(log);

        if (req.getSets() != null) {
            for (DTOs.ExerciseSetRequest s : req.getSets()) {
                Exercise ex = exerciseService.getById(s.getExerciseId());
                ExerciseSet set = ExerciseSet.builder()
                        .workoutLog(saved).exercise(ex)
                        .setNumber(s.getSetNumber()).reps(s.getReps())
                        .weight(s.getWeight()).notes(s.getNotes()).build();
                saved.getSets().add(set);
            }
        }
        return toResponse(logRepo.save(saved));
    }

    public WorkoutLogResponse getByDate(String email, LocalDate date) {
        User user = authService.getUser(email);
        return logRepo.findByUserIdAndDateWithSets(user.getId(), date)
                .map(this::toResponse).orElse(null);
    }

    public List<WorkoutLogResponse> getRange(String email, LocalDate start, LocalDate end) {
        User user = authService.getUser(email);
        return logRepo.findByUserIdAndDateRangeWithSets(user.getId(), start, end)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<WorkoutLogResponse> getAll(String email) {
        User user = authService.getUser(email);
        return logRepo.findByUserIdOrderByDateDesc(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private WorkoutLogResponse toResponse(WorkoutLog w) {
        WorkoutLogResponse r = new WorkoutLogResponse();
        r.setId(w.getId()); r.setDate(w.getDate()); r.setNotes(w.getNotes());
        List<ExerciseSetResponse> sets = new ArrayList<>();
        if (w.getSets() != null) {
            for (ExerciseSet s : w.getSets()) {
                ExerciseSetResponse sr = new ExerciseSetResponse();
                sr.setId(s.getId()); sr.setExerciseId(s.getExercise().getId());
                sr.setExerciseName(s.getExercise().getName());
                sr.setMuscleGroup(s.getExercise().getMuscleGroup());
                sr.setSetNumber(s.getSetNumber()); sr.setReps(s.getReps());
                sr.setWeight(s.getWeight()); sr.setNotes(s.getNotes());
                sets.add(sr);
            }
        }
        r.setSets(sets);
        return r;
    }
}
