package com.fitnesstracker.service;

import com.fitnesstracker.dto.DTOs.*;
import com.fitnesstracker.entity.*;
import com.fitnesstracker.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExcelExportService {

    @Autowired private WorkoutLogService workoutLogService;
    @Autowired private WeightLogService weightLogService;
    @Autowired private WeeklyPlanService weeklyPlanService;
    @Autowired private AuthService authService;

    private static final String[] DAYS = {"", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    public byte[] generateWeeklyReport(String email, LocalDate weekStart) throws IOException {
        LocalDate weekEnd = weekStart.plusDays(6);
        XSSFWorkbook wb = new XSSFWorkbook();

        // Styles
        CellStyle headerStyle = createHeaderStyle(wb, new byte[]{(byte)34, (byte)34, (byte)51});       // dark navy
        CellStyle subHeaderStyle = createHeaderStyle(wb, new byte[]{(byte)60, (byte)60, (byte)90});
        CellStyle accentStyle = createHeaderStyle(wb, new byte[]{(byte)201, (byte)168, (byte)76});     // gold
        CellStyle dataStyle = createDataStyle(wb);
        CellStyle numberStyle = createNumberStyle(wb);
        CellStyle dateStyle = createDateStyle(wb);
        CellStyle titleStyle = createTitleStyle(wb);

        // ── Sheet 1: Weekly Exercise Log ──────────────────────────────────
        buildExerciseSheet(wb, email, weekStart, weekEnd,
                headerStyle, subHeaderStyle, accentStyle, dataStyle, numberStyle, dateStyle, titleStyle);

        // ── Sheet 2: Weekly Weight Log ────────────────────────────────────
        buildWeightSheet(wb, email, weekStart, weekEnd,
                headerStyle, accentStyle, dataStyle, numberStyle, dateStyle, titleStyle);

        // ── Sheet 3: Weekly Plan Reference ───────────────────────────────
        buildWeeklyPlanSheet(wb, email, headerStyle, accentStyle, dataStyle, titleStyle);

        // ── Sheet 4: Progress Summary ─────────────────────────────────────
        buildSummarySheet(wb, email, weekStart, weekEnd, headerStyle, accentStyle, dataStyle, numberStyle, titleStyle);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        wb.close();
        return out.toByteArray();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Sheet 1 — Exercise Log
    // ─────────────────────────────────────────────────────────────────────────
    private void buildExerciseSheet(XSSFWorkbook wb, String email, LocalDate start, LocalDate end,
            CellStyle header, CellStyle subHeader, CellStyle accent, CellStyle data, CellStyle number, CellStyle date, CellStyle title) {

        XSSFSheet sheet = wb.createSheet("📋 Exercise Log");
        sheet.setColumnWidth(0, 5000); // Date
        sheet.setColumnWidth(1, 5000); // Day
        sheet.setColumnWidth(2, 7000); // Exercise
        sheet.setColumnWidth(3, 4000); // Muscle Group
        sheet.setColumnWidth(4, 2500); // Set #
        sheet.setColumnWidth(5, 2500); // Reps
        sheet.setColumnWidth(6, 3000); // Weight (kg)
        sheet.setColumnWidth(7, 5000); // Notes

        int row = 0;

        // Title
        Row titleRow = sheet.createRow(row++);
        titleRow.setHeight((short)700);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("💪 WEEKLY EXERCISE LOG — " + start.format(DateTimeFormatter.ofPattern("dd MMM")) + " to " + end.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        titleCell.setCellStyle(title);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

        row++; // blank

        // Column headers
        Row headerRow = sheet.createRow(row++);
        headerRow.setHeight((short)450);
        String[] cols = {"Date", "Day", "Exercise", "Muscle Group", "Set #", "Reps", "Weight (kg)", "Notes"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = headerRow.createCell(i);
            c.setCellValue(cols[i]);
            c.setCellStyle(header);
        }

        List<WorkoutLogResponse> logs = workoutLogService.getRange(email, start, end);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (WorkoutLogResponse log : logs) {
            if (log.getSets() == null || log.getSets().isEmpty()) continue;
            String dayName = DAYS[log.getDate().getDayOfWeek().getValue()];

            for (ExerciseSetResponse s : log.getSets()) {
                Row r = sheet.createRow(row++);

                Cell c0 = r.createCell(0); c0.setCellValue(log.getDate().format(fmt)); c0.setCellStyle(date);
                Cell c1 = r.createCell(1); c1.setCellValue(dayName); c1.setCellStyle(data);
                Cell c2 = r.createCell(2); c2.setCellValue(s.getExerciseName()); c2.setCellStyle(data);
                Cell c3 = r.createCell(3); c3.setCellValue(s.getMuscleGroup()); c3.setCellStyle(data);
                Cell c4 = r.createCell(4); c4.setCellValue(s.getSetNumber()); c4.setCellStyle(number);
                Cell c5 = r.createCell(5); c5.setCellValue(s.getReps()); c5.setCellStyle(number);
                Cell c6 = r.createCell(6);
                if (s.getWeight() != null) c6.setCellValue(s.getWeight()); else c6.setCellValue("BW");
                c6.setCellStyle(number);
                Cell c7 = r.createCell(7); c7.setCellValue(s.getNotes() != null ? s.getNotes() : ""); c7.setCellStyle(data);
            }
        }

        if (logs.isEmpty()) {
            Row r = sheet.createRow(row);
            Cell c = r.createCell(0);
            c.setCellValue("No workouts logged for this week.");
            c.setCellStyle(data);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Sheet 2 — Weight Log
    // ─────────────────────────────────────────────────────────────────────────
    private void buildWeightSheet(XSSFWorkbook wb, String email, LocalDate start, LocalDate end,
            CellStyle header, CellStyle accent, CellStyle data, CellStyle number, CellStyle date, CellStyle title) {

        XSSFSheet sheet = wb.createSheet("⚖️ Weight Log");
        sheet.setColumnWidth(0, 4500);
        sheet.setColumnWidth(1, 3500);
        sheet.setColumnWidth(2, 3500);
        sheet.setColumnWidth(3, 3500);
        sheet.setColumnWidth(4, 6000);

        int row = 0;

        Row titleRow = sheet.createRow(row++);
        titleRow.setHeight((short)700);
        Cell tc = titleRow.createCell(0);
        tc.setCellValue("⚖️ WEIGHT TRACKER — " + start.format(DateTimeFormatter.ofPattern("dd MMM")) + " to " + end.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        tc.setCellStyle(title);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));
        row++;

        Row hr = sheet.createRow(row++);
        hr.setHeight((short)450);
        String[] cols = {"Date", "Day", "Weight (kg)", "Change (kg)", "Notes"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = hr.createCell(i); c.setCellValue(cols[i]); c.setCellStyle(header);
        }

        List<WeightLogResponse> weights = weightLogService.getRange(email, start, end);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        int dataStartRow = row;

        for (int i = 0; i < weights.size(); i++) {
            WeightLogResponse w = weights.get(i);
            Row r = sheet.createRow(row++);
            String dayName = DAYS[w.getDate().getDayOfWeek().getValue()];

            Cell c0 = r.createCell(0); c0.setCellValue(w.getDate().format(fmt)); c0.setCellStyle(date);
            Cell c1 = r.createCell(1); c1.setCellValue(dayName); c1.setCellStyle(data);
            Cell c2 = r.createCell(2); c2.setCellValue(w.getWeight()); c2.setCellStyle(number);
            Cell c3 = r.createCell(3);
            if (i == 0) {
                c3.setCellValue("-");
            } else {
                int excelRow = dataStartRow + i + 1; // 1-indexed
                c3.setCellFormula("C" + excelRow + "-C" + (excelRow - 1));
            }
            c3.setCellStyle(number);
            Cell c4 = r.createCell(4); c4.setCellValue(w.getNotes() != null ? w.getNotes() : ""); c4.setCellStyle(data);
        }

        // Summary row
        if (!weights.isEmpty()) {
            row++;
            Row sumRow = sheet.createRow(row++);
            Cell sc = sumRow.createCell(0); sc.setCellValue("WEEK SUMMARY"); sc.setCellStyle(accent);
            sheet.addMergedRegion(new CellRangeAddress(row - 1, row - 1, 0, 1));

            Cell avgLabel = sumRow.createCell(2); avgLabel.setCellValue("Avg:"); avgLabel.setCellStyle(data);
            Cell avgVal = sumRow.createCell(3);
            avgVal.setCellFormula("AVERAGE(C" + (dataStartRow + 1) + ":C" + (dataStartRow + weights.size()) + ")");
            avgVal.setCellStyle(number);

            Row changeRow = sheet.createRow(row++);
            Cell clLabel = changeRow.createCell(2); clLabel.setCellValue("Total Change:"); clLabel.setCellStyle(data);
            Cell clVal = changeRow.createCell(3);
            clVal.setCellFormula("C" + (dataStartRow + weights.size()) + "-C" + (dataStartRow + 1));
            clVal.setCellStyle(number);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Sheet 3 — Weekly Plan
    // ─────────────────────────────────────────────────────────────────────────
    private void buildWeeklyPlanSheet(XSSFWorkbook wb, String email,
            CellStyle header, CellStyle accent, CellStyle data, CellStyle title) {

        XSSFSheet sheet = wb.createSheet("📅 Weekly Plan");
        sheet.setColumnWidth(0, 3500);
        sheet.setColumnWidth(1, 4500);
        sheet.setColumnWidth(2, 8000);

        int row = 0;
        Row titleRow = sheet.createRow(row++);
        titleRow.setHeight((short)700);
        Cell tc = titleRow.createCell(0);
        tc.setCellValue("📅 YOUR WEEKLY TRAINING PLAN");
        tc.setCellStyle(title);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));
        row++;

        Row hr = sheet.createRow(row++);
        hr.setHeight((short)450);
        String[] cols = {"Day #", "Day", "Focus / Muscle Group"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = hr.createCell(i); c.setCellValue(cols[i]); c.setCellStyle(header);
        }

        List<WeeklyPlanResponse> plans = weeklyPlanService.getAll(email);
        // Fill all 7 days
        Map<Integer, WeeklyPlanResponse> planMap = plans.stream()
                .collect(Collectors.toMap(WeeklyPlanResponse::getDayOfWeek, p -> p));

        for (int d = 1; d <= 7; d++) {
            Row r = sheet.createRow(row++);
            Cell c0 = r.createCell(0); c0.setCellValue(d); c0.setCellStyle(data);
            Cell c1 = r.createCell(1); c1.setCellValue(DAYS[d]); c1.setCellStyle(data);
            Cell c2 = r.createCell(2);
            if (planMap.containsKey(d)) {
                c2.setCellValue(planMap.get(d).getDayLabel());
                c2.setCellStyle(accent);
            } else {
                c2.setCellValue("Rest Day");
                c2.setCellStyle(data);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Sheet 4 — Progress Summary
    // ─────────────────────────────────────────────────────────────────────────
    private void buildSummarySheet(XSSFWorkbook wb, String email, LocalDate start, LocalDate end,
            CellStyle header, CellStyle accent, CellStyle data, CellStyle number, CellStyle title) {

        XSSFSheet sheet = wb.createSheet("📊 Progress Summary");
        sheet.setColumnWidth(0, 6000);
        sheet.setColumnWidth(1, 4000);
        sheet.setColumnWidth(2, 4000);

        int row = 0;
        Row titleRow = sheet.createRow(row++);
        titleRow.setHeight((short)700);
        Cell tc = titleRow.createCell(0);
        tc.setCellValue("📊 WEEKLY PROGRESS SUMMARY");
        tc.setCellStyle(title);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));
        row++;

        // Workout count
        List<WorkoutLogResponse> logs = workoutLogService.getRange(email, start, end);
        long workoutDays = logs.stream().filter(l -> l.getSets() != null && !l.getSets().isEmpty()).count();
        long totalSets = logs.stream().mapToLong(l -> l.getSets() != null ? l.getSets().size() : 0).sum();
        long totalReps = logs.stream().flatMap(l -> l.getSets() != null ? l.getSets().stream() : java.util.stream.Stream.empty())
                .mapToLong(ExerciseSetResponse::getReps).sum();

        addSummaryRow(sheet, row++, "📅 Week", start.format(DateTimeFormatter.ofPattern("dd MMM")) + " – " + end.format(DateTimeFormatter.ofPattern("dd MMM yyyy")), header, data);
        addSummaryRow(sheet, row++, "🏋️ Workout Days", String.valueOf(workoutDays), header, data);
        addSummaryRow(sheet, row++, "📦 Total Sets", String.valueOf(totalSets), header, data);
        addSummaryRow(sheet, row++, "🔄 Total Reps", String.valueOf(totalReps), header, data);

        // Weight summary
        List<WeightLogResponse> weights = weightLogService.getRange(email, start, end);
        if (!weights.isEmpty()) {
            row++;
            addSummaryRow(sheet, row++, "⚖️ Start Weight (kg)", String.valueOf(weights.get(0).getWeight()), header, data);
            addSummaryRow(sheet, row++, "⚖️ End Weight (kg)", String.valueOf(weights.get(weights.size() - 1).getWeight()), header, data);
            double change = weights.get(weights.size() - 1).getWeight() - weights.get(0).getWeight();
            addSummaryRow(sheet, row++, "📉 Weight Change (kg)", String.format("%.1f", change), header, data);
        }

        // Exercises per muscle group
        row++;
        Row mhRow = sheet.createRow(row++);
        mhRow.setHeight((short)450);
        Cell mh = mhRow.createCell(0); mh.setCellValue("Sets by Muscle Group This Week"); mh.setCellStyle(header);
        sheet.addMergedRegion(new CellRangeAddress(row - 1, row - 1, 0, 2));

        Map<String, Long> byMuscle = logs.stream()
                .flatMap(l -> l.getSets() != null ? l.getSets().stream() : java.util.stream.Stream.empty())
                .collect(Collectors.groupingBy(ExerciseSetResponse::getMuscleGroup, Collectors.counting()));

        for (Map.Entry<String, Long> e : byMuscle.entrySet()) {
            Row r = sheet.createRow(row++);
            Cell c0 = r.createCell(0); c0.setCellValue(e.getKey()); c0.setCellStyle(data);
            Cell c1 = r.createCell(1); c1.setCellValue(e.getValue()); c1.setCellStyle(number);
        }
    }

    private void addSummaryRow(XSSFSheet sheet, int rowNum, String label, String value, CellStyle labelStyle, CellStyle valStyle) {
        Row r = sheet.createRow(rowNum);
        r.setHeight((short)400);
        Cell c0 = r.createCell(0); c0.setCellValue(label); c0.setCellStyle(labelStyle);
        Cell c1 = r.createCell(1); c1.setCellValue(value); c1.setCellStyle(valStyle);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Style helpers
    // ─────────────────────────────────────────────────────────────────────────
    private CellStyle createHeaderStyle(XSSFWorkbook wb, byte[] rgb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFColor color = new XSSFColor(rgb, null);
        s.setFillForegroundColor(color);
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont font = wb.createFont();
        font.setBold(true); font.setColor(new XSSFColor(new byte[]{(byte)255,(byte)255,(byte)255}, null));
        font.setFontName("Arial"); font.setFontHeightInPoints((short)11);
        s.setFont(font);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN); s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private CellStyle createTitleStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFColor bgColor = new XSSFColor(new byte[]{(byte)10,(byte)10,(byte)20}, null);
        s.setFillForegroundColor(bgColor);
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont font = wb.createFont();
        font.setBold(true); font.setColor(new XSSFColor(new byte[]{(byte)201,(byte)168,(byte)76}, null));
        font.setFontName("Arial"); font.setFontHeightInPoints((short)14);
        s.setFont(font);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setVerticalAlignment(VerticalAlignment.CENTER);
        return s;
    }

    private CellStyle createDataStyle(XSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font font = wb.createFont(); font.setFontName("Arial"); font.setFontHeightInPoints((short)10);
        s.setFont(font);
        s.setBorderBottom(BorderStyle.THIN); s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private CellStyle createNumberStyle(XSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font font = wb.createFont(); font.setFontName("Arial"); font.setFontHeightInPoints((short)10);
        s.setFont(font);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN); s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
        DataFormat df = wb.createDataFormat();
        s.setDataFormat(df.getFormat("0.00"));
        return s;
    }

    private CellStyle createDateStyle(XSSFWorkbook wb) {
        CellStyle s = wb.createCellStyle();
        Font font = wb.createFont(); font.setFontName("Arial"); font.setFontHeightInPoints((short)10);
        s.setFont(font);
        s.setAlignment(HorizontalAlignment.CENTER);
        s.setBorderBottom(BorderStyle.THIN); s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
        return s;
    }

    private CellStyle createAccentStyle(XSSFWorkbook wb) {
        XSSFCellStyle s = wb.createCellStyle();
        XSSFColor color = new XSSFColor(new byte[]{(byte)201,(byte)168,(byte)76}, null);
        s.setFillForegroundColor(color);
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont font = wb.createFont();
        font.setBold(true); font.setFontName("Arial"); font.setFontHeightInPoints((short)10);
        s.setFont(font);
        s.setBorderBottom(BorderStyle.THIN); s.setBorderTop(BorderStyle.THIN);
        s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
        return s;
    }
}
