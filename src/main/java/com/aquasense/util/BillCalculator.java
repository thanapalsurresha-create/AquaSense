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

    /** Melaka domestic minimum charge per month (SAMB tariff from 1 Aug 2025). */
    public static final double MELAKA_MINIMUM_CHARGE = 9.40;

    /** Alert when projected usage is more than 30% above last month. */
    public static final double ALERT_THRESHOLD = 1.30;

    private BillCalculator() {
        // utility class, no objects needed
    }

    /**
     * Tiered bill. Each block charges its own rate only for the m3 inside that block.
     * Example (Melaka, from 1 Aug 2025): 0-20 m3 @ RM0.94, 20-35 m3 @ RM1.69, above 35 m3 @ RM2.26.
     * 25 m3 = 20 x 0.94 + 5 x 1.69 = RM27.25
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
     * Splits the bill into its blocks so the user can see how it was calculated.
     * Each row: {block name, m3 in this block, rate per m3, amount in RM}.
     */
    public static java.util.List<Object[]> breakdown(double usageM3, List<TariffRate> rates) {
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        if (rates == null) {
            return rows;
        }
        for (TariffRate rate : rates) {
            double blockStart = rate.getMinUsage();
            double blockEnd = Math.min(Math.max(usageM3, 0), rate.getUpperLimit());
            double m3InBlock = Math.max(0, blockEnd - blockStart);
            String name = rate.getMaxUsage() == null
                    ? String.format("Above %.0f m³", blockStart)
                    : String.format("%.0f - %.0f m³", blockStart, rate.getMaxUsage());
            rows.add(new Object[] {name, round2(m3InBlock), rate.getRatePerM3(),
                                   round2(m3InBlock * rate.getRatePerM3())});
        }
        return rows;
    }

    /**
     * Minimum monthly charge for a state. Only Melaka's is known (SAMB, RM9.40);
     * other states have no minimum until the admin's tariff data includes one.
     */
    public static double minimumChargeFor(String state) {
        return "Melaka".equalsIgnoreCase(state == null ? "" : state.trim()) ? MELAKA_MINIMUM_CHARGE : 0;
    }

    /** A monthly bill is never lower than the minimum charge. */
    public static double applyMinimumCharge(double bill, double minimumCharge) {
        return Math.max(bill, minimumCharge);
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
