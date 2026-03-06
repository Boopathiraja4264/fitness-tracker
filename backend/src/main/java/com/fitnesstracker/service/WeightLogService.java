package com.fitnesstracker.service;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.entity.*;
import com.fitnesstracker.repository.WeightLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WeightLogService {
    @Autowired private WeightLogRepository repo;
    @Autowired private AuthService authService;

    public WeightLogResponse save(String email, WeightLogRequest req) {
        User user = authService.getUser(email);
        WeightLog log = repo.findByUserIdAndDate(user.getId(), req.getDate())
                .orElse(WeightLog.builder().date(req.getDate()).user(user).build());
        log.setWeight(req.getWeight());
        log.setNotes(req.getNotes());
        return toResponse(repo.save(log));
    }

    public List<WeightLogResponse> getAll(String email) {
        return repo.findByUserIdOrderByDateDesc(authService.getUser(email).getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<WeightLogResponse> getRange(String email, LocalDate start, LocalDate end) {
        return repo.findByUserIdAndDateBetweenOrderByDateAsc(authService.getUser(email).getId(), start, end)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void delete(String email, Long id) {
        WeightLog w = repo.findById(id).orElseThrow();
        if (!w.getUser().getId().equals(authService.getUser(email).getId())) throw new RuntimeException("Unauthorized");
        repo.delete(w);
    }

    private WeightLogResponse toResponse(WeightLog w) {
        WeightLogResponse r = new WeightLogResponse();
        r.setId(w.getId()); r.setDate(w.getDate()); r.setWeight(w.getWeight()); r.setNotes(w.getNotes());
        return r;
    }
}
