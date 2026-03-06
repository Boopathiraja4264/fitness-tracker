package com.fitnesstracker.service;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.entity.Exercise;
import com.fitnesstracker.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExerciseService {
    @Autowired private ExerciseRepository repo;
    @Autowired private AuthService authService;

    public ExerciseResponse create(String email, ExerciseRequest req) {
        Exercise e = Exercise.builder()
                .name(req.getName()).muscleGroup(req.getMuscleGroup())
                .description(req.getDescription()).user(authService.getUser(email)).build();
        return toResponse(repo.save(e));
    }

    public List<ExerciseResponse> getAll(String email) {
        return repo.findByUserIdOrderByMuscleGroupAscNameAsc(authService.getUser(email).getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void delete(String email, Long id) {
        Exercise e = repo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        if (!e.getUser().getId().equals(authService.getUser(email).getId())) throw new RuntimeException("Unauthorized");
        repo.delete(e);
    }

    public Exercise getById(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Exercise not found: " + id)); }

    public ExerciseResponse toResponse(Exercise e) {
        ExerciseResponse r = new ExerciseResponse();
        r.setId(e.getId()); r.setName(e.getName());
        r.setMuscleGroup(e.getMuscleGroup()); r.setDescription(e.getDescription());
        return r;
    }
}
