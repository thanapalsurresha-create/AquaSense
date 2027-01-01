package com.aquasense.util;

import com.aquasense.model.MeterReading;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Smart features on top of the bill prediction:
 * litres per person per day, leak check, reading reminder and water-saving tips.
 * Pure logic (no Swing, no SQL), so it can be tested on its own.
 */
public class SmartInsights {

    /** Malaysian average domestic use, litres per person per day (used for comparison). */
    public static final double MALAYSIA_AVERAGE_LCD = 225;

    /** Remind the user when the last reading is older than this. */
    public static final int REMINDER_DAYS = 7;

    /** Possible leak when the latest daily use is this many times the usual daily use. */
    public static final double LEAK_FACTOR = 2.0;

    /** Litres per person per day = m³ x 1000 ÷ people ÷ days. */
    public static double litresPerPersonPerDay(double usageM3, int people, int days) {
        if (people <= 0 || days <= 0 || !Double.isFinite(usageM3)) {
            return Double.NaN;
        }
        return usageM3 * 1000 / people / days;
    }

    /** Days since the latest reading (or -1 when there is no reading). */
    public static long daysSinceLastReading(List<MeterReading> readings, LocalDate today) {
        LocalDate latest = null;
        for (MeterReading r : readings) {
            if (!r.getReadingDate().isAfter(today) && (latest == null || r.getReadingDate().isAfter(latest))) {
                latest = r.getReadingDate();
            }
        }
        return latest == null ? -1 : ChronoUnit.DAYS.between(latest, today);
    }

    public static boolean needsReminder(List<MeterReading> readings, LocalDate today) {
        long days = daysSinceLastReading(readings, today);
        return days < 0 || days > REMINDER_DAYS;
    }

    /** Result of the leak check. */
    public static class LeakCheck {
        public final boolean possibleLeak;
        public final double latestPerDay;   // m³ per day between the last two readings
        public final double usualPerDay;    // m³ per day before that
        public final boolean enoughData;

        LeakCheck(boolean possibleLeak, double latestPerDay, double usualPerDay, boolean enoughData) {
            this.possibleLeak = possibleLeak;
            this.latestPerDay = latestPerDay;
            this.usualPerDay = usualPerDay;
            this.enoughData = enoughData;
        }
    }

    /**
     * Compares the daily use between the last two readings with the usual daily use
     * (all earlier readings). A big sudden jump can mean a leak.
     */
    public static LeakCheck leakCheck(List<MeterReading> readings) {
        List<MeterReading> sorted = new ArrayList<>();
        for(MeterReading r:readings) if(!r.getReadingDate().isAfter(LocalDate.now())) sorted.add(r);
        sorted.sort(Comparator.comparing(MeterReading::getReadingDate));
        if (sorted.size() < 3) {
            return new LeakCheck(false, 0, 0, false);
        }
        MeterReading last = sorted.get(sorted.size() - 1);
        MeterReading beforeLast = sorted.get(sorted.size() - 2);
        MeterReading first = sorted.get(0);

        long lastDays = ChronoUnit.DAYS.between(beforeLast.getReadingDate(), last.getReadingDate());
        long usualDays = ChronoUnit.DAYS.between(first.getReadingDate(), beforeLast.getReadingDate());
        if (lastDays <= 0 || usualDays <= 0) {
            return new LeakCheck(false, 0, 0, false);
        }
        double latestPerDay = (last.getReadingValue() - beforeLast.getReadingValue()) / lastDays;
        double usualPerDay = (beforeLast.getReadingValue() - first.getReadingValue()) / usualDays;
        if(latestPerDay<0 || usualPerDay<0) return new LeakCheck(false,0,0,false);
        boolean leak = latestPerDay > 0 && latestPerDay > usualPerDay * LEAK_FACTOR;
        return new LeakCheck(leak, latestPerDay, usualPerDay, true);
    }

    /** Short water-saving tips, picked for the user's situation. */
    public static List<String> tips(boolean highUsage, boolean possibleLeak, double lcd) {
        List<String> tips = new ArrayList<>();
        if (possibleLeak) {
            tips.add("Close all taps and watch the meter for 30 minutes. If the number moves, investigate a possible leak.");
            tips.add("Check the toilet: put a few drops of colouring in the tank. Colour in the bowl = leak.");
        }
        if (highUsage || lcd > MALAYSIA_AVERAGE_LCD) {
            tips.add("Take shorter showers: 5 minutes instead of 10 saves about 45 litres.");
            tips.add("Turn off the tap while brushing your teeth or washing dishes.");
            tips.add("Run the washing machine only with a full load.");
        }
        if (tips.isEmpty()) {
            tips.add("Keep entering readings every week. Inspect your meter if usage changes unexpectedly.");
        }
        return tips;
    }
}
