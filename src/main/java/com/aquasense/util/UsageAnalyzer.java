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
     * Usage per month, oldest first. A month is included only if there is a reading
     * in that month AND a reading before it (so we know the starting meter value).
     */
    public static Map<YearMonth, Double> monthlyUsage(List<MeterReading> readings) {
        Map<YearMonth, Double> result = new LinkedHashMap<>();
        List<MeterReading> sorted = sortByDate(readings);
        if (sorted.size() < 2) {
            return result;
        }
        YearMonth first = YearMonth.from(sorted.get(0).getReadingDate());
        YearMonth last = YearMonth.from(sorted.get(sorted.size() - 1).getReadingDate());

        for (YearMonth month = first; !month.isAfter(last); month = month.plusMonths(1)) {
            MeterReading start = lastReadingBefore(sorted, month.atDay(1));
            MeterReading end = lastReadingOnOrBefore(sorted, month.atEndOfMonth());
            boolean hasReadingInMonth = end != null && !end.getReadingDate().isBefore(month.atDay(1));
            if (start != null && hasReadingInMonth) {
                double used = end.getReadingValue() - start.getReadingValue();
                result.put(month, Math.max(0, round2(used)));
            }
        }
        return result;
    }

    /** Usage so far in the given month, and how many days it covers. */
    public static MonthSoFar usageSoFar(List<MeterReading> readings, YearMonth month) {
        List<MeterReading> sorted = sortByDate(readings);
        MeterReading start = lastReadingBefore(sorted, month.atDay(1));
        MeterReading end = lastReadingOnOrBefore(sorted, month.atEndOfMonth());

        if (start == null || end == null || end.getReadingDate().isBefore(month.atDay(1))) {
            return new MonthSoFar(0, 0, null);   // no reading yet this month
        }
        double used = Math.max(0, end.getReadingValue() - start.getReadingValue());
        long days = ChronoUnit.DAYS.between(start.getReadingDate(), end.getReadingDate());
        return new MonthSoFar(round2(used), Math.max(1, days), end.getReadingDate());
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
