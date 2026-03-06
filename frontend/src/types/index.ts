export interface User { email: string; fullName: string; token: string; }

export interface Exercise { id: number; name: string; muscleGroup: string; description?: string; }

export interface WeeklyPlan { id: number; dayOfWeek: number; dayName: string; dayLabel: string; }

export interface ExerciseSet {
  id?: number; exerciseId: number; exerciseName?: string; muscleGroup?: string;
  setNumber: number; reps: number; weight?: number; notes?: string;
}

export interface WorkoutLog { id?: number; date: string; notes?: string; sets: ExerciseSet[]; }

export interface WeightLog { id?: number; date: string; weight: number; notes?: string; }

export const MUSCLE_GROUPS = ['Chest','Back','Legs','Shoulders','Arms','Core','Cardio','Full Body'];

export const DAY_NAMES = ['','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday'];
