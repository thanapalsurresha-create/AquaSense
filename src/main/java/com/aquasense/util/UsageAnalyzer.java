package com.aquasense.util;

import com.aquasense.model.MeterReading;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Cumulative readings are end-of-day observations. Consumption belongs to
 * (previous reading date, current reading date], apportioned across months when needed. */
public final class UsageAnalyzer {
    private UsageAnalyzer() {}
    public static class MonthSoFar {
        public final double usage;
        public final long daysCounted;
        public final LocalDate latestReadingDate, coverageStart;
        public final boolean apportioned;
        public MonthSoFar(double usage, long days, LocalDate latest) {
            this(usage, days, latest, latest == null ? null : latest.minusDays(days - 1), false);
        }
        private MonthSoFar(double usage, long days, LocalDate latest, LocalDate start, boolean apportioned) {
            this.usage = usage; this.daysCounted = days; this.latestReadingDate = latest;
            this.coverageStart = start; this.apportioned = apportioned;
        }
        public boolean available() { return daysCounted > 0; }
        public boolean complete(YearMonth month) { return daysCounted == month.lengthOfMonth(); }
        public String description(YearMonth month) {
            if (!available()) return "No measurable interval (need two readings)";
            return daysCounted + "/" + month.lengthOfMonth() + " days covered"
                + " (" + coverageStart + " to " + latestReadingDate + ")"
                + (apportioned ? "; estimated allocation across months" : "")
                + (complete(month) ? "" : "; incomplete month");
        }
    }
    public static MonthSoFar usageSoFar(List<MeterReading> readings, YearMonth month) {
        return usageSoFar(readings, month, LocalDate.now());
    }
    public static MonthSoFar usageSoFar(List<MeterReading> readings, YearMonth month, LocalDate today) {
        List<MeterReading> sorted = sorted(readings, today);
        long days = 0; double usage = 0; LocalDate start = null, end = null;
        boolean apportioned = false;
        for (int i = 1; i < sorted.size(); i++) {
            MeterReading a = sorted.get(i-1), b = sorted.get(i);
            long interval = ChronoUnit.DAYS.between(a.getReadingDate(), b.getReadingDate());
            double delta = b.getReadingValue() - a.getReadingValue();
            if (interval <= 0 || !Double.isFinite(delta) || delta < 0) continue;
            LocalDate from = a.getReadingDate().plusDays(1);
            LocalDate to = b.getReadingDate();
            LocalDate lo = from.isBefore(month.atDay(1)) ? month.atDay(1) : from;
            LocalDate hi = to.isAfter(month.atEndOfMonth()) ? month.atEndOfMonth() : to;
            if (hi.isBefore(lo)) continue;
            long overlap = ChronoUnit.DAYS.between(lo, hi) + 1;
            days += overlap; usage += delta * overlap / interval;
            if (start == null) start = lo;
            end = hi;
            apportioned |= overlap != interval;
        }
        return new MonthSoFar(days == 0 ? Double.NaN : usage, days, end, start, apportioned);
    }
    private static List<MeterReading> sorted(List<MeterReading> readings, LocalDate today) {
        List<MeterReading> result = new ArrayList<>();
        for (MeterReading r : readings)
            if (r.getReadingDate() != null && !r.getReadingDate().isAfter(today)
                && Double.isFinite(r.getReadingValue()) && r.getReadingValue() >= 0) result.add(r);
        result.sort(Comparator.comparing(MeterReading::getReadingDate).thenComparing(MeterReading::getReadingId));
        return result;
    }
    public static Map<YearMonth, Double> monthlyUsage(List<MeterReading> readings) {
        Map<YearMonth, Double> result = new LinkedHashMap<>();
        List<MeterReading> s = sorted(readings, LocalDate.now());
        if (s.size() < 2) return result;
        for (YearMonth m = YearMonth.from(s.get(0).getReadingDate()); !m.isAfter(YearMonth.from(s.get(s.size()-1).getReadingDate())); m=m.plusMonths(1)) {
            MonthSoFar x = usageSoFar(s,m);
            if (x.available()) result.put(m,x.usage);
        }
        return result;
    }
}
