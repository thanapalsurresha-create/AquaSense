package com.aquasense.util;

import com.aquasense.model.MeterReading;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns meter readings into water usage.
 *
 * A meter reading is the TOTAL number on the meter (like a car's odometer),
 * so usage = this reading - the previous reading.
 * Example: 30 Nov = 1270 m3, 3 Dec = 1274 m3 -> 4 m3 used in December so far.
 */
public final class UsageAnalyzer {

    private UsageAnalyzer() {
        // utility class
    }

    /** Usage for the month that is still running (e.g. this month so far). */
    public static class MonthSoFar {
        public final double usage;        // m3 used so far
        public final long daysCounted;    // number of days that usage covers
        public final LocalDate latestReadingDate;

        public MonthSoFar(double usage, long daysCounted, LocalDate latestReadingDate) {
            this.usage = usage;
            this.daysCounted = daysCounted;
            this.latestReadingDate = latestReadingDate;
        }
    }

    /**
     * Usage per month, oldest first.
     *
     * The water used between two readings is shared out evenly over the days
     * between them, so each month only gets its own days.
     * Example: 3 Dec = 1274, 4 Jan = 1303 -> 29 m3 over 32 days (0.906 m3 a day):
     * December gets 28 days (25.4 m3) and January gets 4 days (3.6 m3).
     */
    public static Map<YearMonth, Double> monthlyUsage(List<MeterReading> readings) {
        Map<YearMonth, Double> result = new LinkedHashMap<>();
        List<MeterReading> sorted = sortByDate(readings);
        for (int i = 1; i < sorted.size(); i++) {
            addDailyShare(result, sorted.get(i - 1), sorted.get(i), null);
        }
        for (Map.Entry<YearMonth, Double> e : result.entrySet()) {
            e.setValue(Math.max(0, round2(e.getValue())));
        }
        return result;
    }

    /** Usage so far in the given month (up to the latest reading in it), and how many days it covers. */
    public static MonthSoFar usageSoFar(List<MeterReading> readings, YearMonth month) {
        List<MeterReading> sorted = sortByDate(readings);
        MeterReading start = lastReadingBefore(sorted, month.atDay(1));
        MeterReading end = lastReadingOnOrBefore(sorted, month.atEndOfMonth());

        if (start == null || end == null || end.getReadingDate().isBefore(month.atDay(1))) {
            return new MonthSoFar(0, 0, null);   // no reading yet this month
        }
        double used = 0;
        for (int i = 1; i < sorted.size(); i++) {
            MeterReading a = sorted.get(i - 1);
            MeterReading b = sorted.get(i);
            if (b.getReadingDate().isAfter(end.getReadingDate())) {
                break;   // after the latest reading of this month: not known yet
            }
            Map<YearMonth, Double> share = new LinkedHashMap<>();
            addDailyShare(share, a, b, month);
            used += share.getOrDefault(month, 0.0);
        }
        // days of this month covered: day 1 up to the latest reading
        long days = ChronoUnit.DAYS.between(month.atDay(1), end.getReadingDate()) + 1;
        return new MonthSoFar(round2(Math.max(0, used)), Math.max(1, days), end.getReadingDate());
    }

    /**
     * Shares the usage between reading a and reading b evenly over the days after a,
     * up to and including b's date. If onlyMonth is not null, only that month is added.
     */
    private static void addDailyShare(Map<YearMonth, Double> result, MeterReading a, MeterReading b,
                                      YearMonth onlyMonth) {
        long days = ChronoUnit.DAYS.between(a.getReadingDate(), b.getReadingDate());
        if (days <= 0) {
            return;
        }
        double perDay = (b.getReadingValue() - a.getReadingValue()) / days;
        for (LocalDate d = a.getReadingDate().plusDays(1); !d.isAfter(b.getReadingDate()); d = d.plusDays(1)) {
            YearMonth m = YearMonth.from(d);
            if (onlyMonth == null || onlyMonth.equals(m)) {
                result.merge(m, perDay, Double::sum);
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    private static List<MeterReading> sortByDate(List<MeterReading> readings) {
        List<MeterReading> sorted = new ArrayList<>(readings);
        sorted.sort(Comparator.comparing(MeterReading::getReadingDate)
                .thenComparing(MeterReading::getReadingId));
        return sorted;
    }

    /** Latest reading strictly before the given date. */
    private static MeterReading lastReadingBefore(List<MeterReading> sorted, LocalDate date) {
        MeterReading found = null;
        for (MeterReading r : sorted) {
            if (r.getReadingDate().isBefore(date)) {
                found = r;
            }
        }
        return found;
    }

    /** Latest reading on or before the given date. */
    private static MeterReading lastReadingOnOrBefore(List<MeterReading> sorted, LocalDate date) {
        MeterReading found = null;
        for (MeterReading r : sorted) {
            if (!r.getReadingDate().isAfter(date)) {
                found = r;
            }
        }
        return found;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
