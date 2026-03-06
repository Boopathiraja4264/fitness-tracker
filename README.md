# 💪 IRON — Fitness Tracker

A full-stack fitness tracking web app built with **Java 25 + Spring Boot** and **React TypeScript**.

## ✨ Features

| Feature | Description |
|---------|-------------|
| 📋 **Weekly Plan** | Set a fixed training focus for each day (e.g. Mon=Chest, Tue=Back) |
| 🏋️ **Workout Logger** | Log exercises with sets, reps, and weight per day |
| ⚖️ **Weight Tracker** | Log your daily body weight with trend chart |
| 📚 **Exercise Library** | Build your own list of exercises by muscle group |
| 📊 **Excel Export** | Download a full weekly report: exercise log, weight log, plan & summary |

## 🏗️ Tech Stack

| Layer | Tech |
|-------|------|
| Backend | Java 25, Spring Boot 3.5, Spring Security, JPA, Apache POI |
| Database | PostgreSQL |
| Auth | JWT |
| Frontend | React 18, TypeScript, Chart.js |

## 🚀 Quick Start

```bash
# 1. Create DB
createdb fitness_tracker

# 2. Run backend
cd backend
export DB_USERNAME=postgres DB_PASSWORD=password
mvn spring-boot:run

# 3. Run frontend
cd frontend
npm install && npm start
```

Open **http://localhost:3000**, register, and start tracking!

## 📁 Structure

```
fitness-tracker/
├── backend/         ← Spring Boot API
│   └── src/main/java/com/fitnesstracker/
│       ├── entity/      (User, Exercise, WorkoutLog, ExerciseSet, WeightLog, WeeklyPlan)
│       ├── service/     (Auth, Exercise, WorkoutLog, Weight, WeeklyPlan, ExcelExport)
│       ├── controller/  (All REST endpoints)
│       └── security/    (JWT)
├── frontend/        ← React TypeScript
│   └── src/pages/   (Dashboard, WorkoutPage, WeightPage, ExercisesPage, WeeklyPlanPage)
├── .vscode/         ← VS Code config (one-click run tasks)
└── docker-compose.yml
```

## 📤 Excel Export

Click **"Export This Week"** on the dashboard to download a `.xlsx` file with 4 sheets:
1. **📋 Exercise Log** — every set, rep, and weight for the week
2. **⚖️ Weight Log** — daily weight with change formulas
3. **📅 Weekly Plan** — your fixed training schedule
4. **📊 Progress Summary** — totals, averages, sets by muscle group
