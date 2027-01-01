package com.aquasense.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Reads a date the user typed, in any common format:
 * 2026-12-30, 20261230, 30/12/2026, 30-12-2026, 2026/12/30.
 */
public class DateInput {

    private static final DateTimeFormatter[] FORMATS = {
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("d-M-uuuu").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("uuuu/M/d").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(ResolverStyle.STRICT)
    };

    /** Blank means all; otherwise accept a real date or a real calendar month. */
    public static String normalizeSearch(String text, LocalDate today) {
        String t = text.trim();
        if (t.isEmpty()) return "";
        try {
            if (t.matches("[0-9]{4}-[0-9]{2}")) {
                java.time.YearMonth month = java.time.YearMonth.parse(t);
                if (month.getYear() < 1000 || month.isAfter(java.time.YearMonth.from(today)))
                    throw new IllegalArgumentException();
                return month.toString();
            }
            LocalDate date = parse(t);
            if (date.getYear() < 1000 || date.isAfter(today)) throw new IllegalArgumentException();
            return date.toString();
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Enter a valid past/today date (YYYY-MM-DD, YYYYMMDD, DD/MM/YYYY), or month (YYYY-MM).");
        }
    }

    /** Returns the date, or throws DateTimeParseException if no format fits. */
    public static LocalDate parse(String text) {
        String t = text.trim();
        for (DateTimeFormatter f : FORMATS) {
            try {
                return LocalDate.parse(t, f);
            } catch (DateTimeParseException ignored) {
                // try the next format
            }
        }
        throw new DateTimeParseException("Unknown date format", t, 0);
    }
}
