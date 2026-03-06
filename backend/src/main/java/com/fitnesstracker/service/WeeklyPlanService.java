package com.fitnesstracker.service;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.entity.WeeklyPlan;
import com.fitnesstracker.repository.WeeklyPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WeeklyPlanService {
    @Autowired private WeeklyPlanRepository repo;
    @Autowired private AuthService authService;

    private static final String[] DAY_NAMES = {"", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    public WeeklyPlanResponse save(String email, WeeklyPlanRequest req) {
        var user = authService.getUser(email);
        // upsert — one entry per day
        WeeklyPlan plan = repo.findByUserIdAndDayOfWeek(user.getId(), req.getDayOfWeek())
                .orElse(WeeklyPlan.builder().dayOfWeek(req.getDayOfWeek()).user(user).build());
        plan.setDayLabel(req.getDayLabel());
        return toResponse(repo.save(plan));
    }

    public List<WeeklyPlanResponse> getAll(String email) {
        return repo.findByUserIdOrderByDayOfWeekAsc(authService.getUser(email).getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void delete(String email, Long id) {
        WeeklyPlan p = repo.findById(id).orElseThrow();
        if (!p.getUser().getId().equals(authService.getUser(email).getId())) throw new RuntimeException("Unauthorized");
        repo.delete(p);
    }

    private WeeklyPlanResponse toResponse(WeeklyPlan p) {
        WeeklyPlanResponse r = new WeeklyPlanResponse();
        r.setId(p.getId()); r.setDayOfWeek(p.getDayOfWeek());
        r.setDayLabel(p.getDayLabel()); r.setDayName(DAY_NAMES[p.getDayOfWeek()]);
        return r;
    }
}
