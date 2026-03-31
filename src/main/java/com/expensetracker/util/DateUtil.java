package com.expensetracker.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DateUtil {

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter DB       = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static String toDisplay(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY);
    }

    public static String toDB(LocalDate date) {
        return date == null ? "" : date.format(DB);
    }

    public static LocalDate fromDB(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return LocalDate.now();
        return LocalDate.parse(dateStr, DB);
    }

    public static String todayDB() {
        return toDB(LocalDate.now());
    }

    public static String currentMonthYear() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
    }

    private DateUtil() {}
}
