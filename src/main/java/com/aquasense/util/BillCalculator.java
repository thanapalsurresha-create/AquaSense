package com.aquasense.util;

import com.aquasense.model.TariffRate;
import java.util.List;

/**
 * Calculation rules for AquaSense:
 *  - tiered (block) water bill
 *  - month-end usage projection
 *  - high-usage alert check
 * All methods are static: they only take numbers in and give numbers back.
 */
public final class BillCalculator {

    /** Alert when projected usage is more than 30% above last month. */
    public static final double ALERT_THRESHOLD = 1.30;

    private BillCalculator() {
        // utility class, no objects needed
    }

    /**
     * Tiered bill. Each block charges its own rate only for the m3 inside that block.
     * Example (Melaka): 0-20 m3 @ RM0.80, 20-35 m3 @ RM1.40, above 35 m3 @ RM1.60.
     * 25 m3 = 20 x 0.80 + 5 x 1.40 = RM23.00
     */
    public static double calculateBill(double usageM3, List<TariffRate> rates) {
        if (usageM3 <= 0 || rates == null) {
            return 0;
        }
        double bill = 0;
        for (TariffRate rate : rates) {
            double blockStart = rate.getMinUsage();
            double blockEnd = Math.min(usageM3, rate.getUpperLimit());
            if (blockEnd > blockStart) {
                bill += (blockEnd - blockStart) * rate.getRatePerM3();
            }
        }
        return round2(bill);
    }

    /**
     * Projects the month-end usage from the usage so far.
     * Example: 4 m3 used in 3 days, 31-day month -> 4 / 3 x 31 = 41.3 m3
     */
    public static double projectMonthEnd(double usageSoFar, long daysCounted, int daysInMonth) {
        if (usageSoFar <= 0 || daysCounted <= 0) {
            return 0;
        }
        double dailyAverage = usageSoFar / daysCounted;
        return round2(dailyAverage * daysInMonth);
    }

    /** True when the projected usage is more than 30% higher than last month. */
    public static boolean isHighUsage(double projectedUsage, double lastMonthUsage) {
        return lastMonthUsage > 0 && projectedUsage > lastMonthUsage * ALERT_THRESHOLD;
    }

    /** Percentage change from "before" to "after", e.g. 23 -> 41.3 = +79.6%. */
    public static double percentChange(double after, double before) {
        if (before <= 0) {
            return 0;
        }
        return (after - before) / before * 100;
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
