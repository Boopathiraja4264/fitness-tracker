package com.fitnesstracker.controller;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;

// ── Auth ──────────────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/auth")
class AuthController {
    @Autowired AuthService authService;
    @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest r) { return ResponseEntity.ok(authService.register(r)); }
    @PostMapping("/login")    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest r)    { return ResponseEntity.ok(authService.login(r)); }
}

// ── Exercises ─────────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/exercises")
class ExerciseController {
    @Autowired ExerciseService svc;
    @PostMapping      public ResponseEntity<ExerciseResponse>       create(@AuthenticationPrincipal UserDetails u, @Valid @RequestBody ExerciseRequest r) { return ResponseEntity.ok(svc.create(u.getUsername(), r)); }
    @GetMapping       public ResponseEntity<List<ExerciseResponse>> getAll(@AuthenticationPrincipal UserDetails u)                                       { return ResponseEntity.ok(svc.getAll(u.getUsername())); }
    @DeleteMapping("/{id}") public ResponseEntity<Void>            delete(@AuthenticationPrincipal UserDetails u, @PathVariable Long id)                 { svc.delete(u.getUsername(), id); return ResponseEntity.noContent().build(); }
}

// ── Weekly Plan ───────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/weekly-plan")
class WeeklyPlanController {
    @Autowired WeeklyPlanService svc;
    @PostMapping  public ResponseEntity<WeeklyPlanResponse>       save(@AuthenticationPrincipal UserDetails u, @Valid @RequestBody WeeklyPlanRequest r) { return ResponseEntity.ok(svc.save(u.getUsername(), r)); }
    @GetMapping   public ResponseEntity<List<WeeklyPlanResponse>> getAll(@AuthenticationPrincipal UserDetails u)                                        { return ResponseEntity.ok(svc.getAll(u.getUsername())); }
    @DeleteMapping("/{id}") public ResponseEntity<Void>          delete(@AuthenticationPrincipal UserDetails u, @PathVariable Long id)                  { svc.delete(u.getUsername(), id); return ResponseEntity.noContent().build(); }
}

// ── Workout Logs ──────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/workouts")
class WorkoutController {
    @Autowired WorkoutLogService svc;

    @PostMapping
    public ResponseEntity<WorkoutLogResponse> save(@AuthenticationPrincipal UserDetails u, @Valid @RequestBody WorkoutLogRequest r) {
        return ResponseEntity.ok(svc.save(u.getUsername(), r));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<WorkoutLogResponse> byDate(@AuthenticationPrincipal UserDetails u,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        WorkoutLogResponse res = svc.getByDate(u.getUsername(), date);
        return res != null ? ResponseEntity.ok(res) : ResponseEntity.noContent().build();
    }

    @GetMapping("/range")
    public ResponseEntity<List<WorkoutLogResponse>> byRange(@AuthenticationPrincipal UserDetails u,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(svc.getRange(u.getUsername(), start, end));
    }

    @GetMapping
    public ResponseEntity<List<WorkoutLogResponse>> all(@AuthenticationPrincipal UserDetails u) {
        return ResponseEntity.ok(svc.getAll(u.getUsername()));
    }
}

// ── Weight Logs ───────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/weight")
class WeightController {
    @Autowired WeightLogService svc;

    @PostMapping public ResponseEntity<WeightLogResponse>       save(@AuthenticationPrincipal UserDetails u, @Valid @RequestBody WeightLogRequest r) { return ResponseEntity.ok(svc.save(u.getUsername(), r)); }
    @GetMapping  public ResponseEntity<List<WeightLogResponse>> all(@AuthenticationPrincipal UserDetails u)                                          { return ResponseEntity.ok(svc.getAll(u.getUsername())); }

    @GetMapping("/range")
    public ResponseEntity<List<WeightLogResponse>> range(@AuthenticationPrincipal UserDetails u,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(svc.getRange(u.getUsername(), start, end));
    }

    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails u, @PathVariable Long id) { svc.delete(u.getUsername(), id); return ResponseEntity.noContent().build(); }
}

// ── Excel Export ──────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/export")
class ExportController {
    @Autowired ExcelExportService svc;

    @GetMapping("/weekly")
    public ResponseEntity<byte[]> exportWeek(@AuthenticationPrincipal UserDetails u,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) throws IOException {
        if (weekStart == null) {
            // Default to current Monday
            LocalDate today = LocalDate.now();
            weekStart = today.with(WeekFields.ISO.dayOfWeek(), 1);
        }
        byte[] excel = svc.generateWeeklyReport(u.getUsername(), weekStart);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        String filename = "fitness-report-" + weekStart + ".xlsx";
        headers.setContentDispositionFormData("attachment", filename);
        return new ResponseEntity<>(excel, headers, HttpStatus.OK);
    }
}
